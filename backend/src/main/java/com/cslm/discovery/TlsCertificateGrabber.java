package com.cslm.discovery;

import javax.net.ssl.SNIHostName;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.List;
import java.util.regex.Pattern;

public class TlsCertificateGrabber {
    private static final Pattern IP_LITERAL = Pattern.compile("^[0-9.]+$|.*:.*");

    private final SSLSocketFactory socketFactory;
    private final int connectTimeoutMs;
    private final int readTimeoutMs;

    public TlsCertificateGrabber(int connectTimeoutMs, int readTimeoutMs) {
        this.connectTimeoutMs = connectTimeoutMs;
        this.readTimeoutMs = readTimeoutMs;
        try {
            SSLContext context = SSLContext.getInstance("TLS");
            context.init(null, new TrustManager[]{new InventoryOnlyTrustManager()}, new SecureRandom());
            this.socketFactory = context.getSocketFactory();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo inicializar TLS para el escáner", e);
        }
    }

    public record Result(String host, int port, X509Certificate certificate, String error) {
        public boolean ok() {
            return certificate != null;
        }
    }

    public Result grab(String host, int port) {
        try (Socket plain = new Socket()) {
            plain.connect(new InetSocketAddress(host, port), connectTimeoutMs);
            plain.setSoTimeout(readTimeoutMs);
            try (SSLSocket ssl = (SSLSocket) socketFactory.createSocket(plain, host, port, true)) {
                if (!IP_LITERAL.matcher(host).matches()) {
                    try {
                        SSLParameters params = ssl.getSSLParameters();
                        params.setServerNames(List.of(new SNIHostName(host)));
                        ssl.setSSLParameters(params);
                    } catch (IllegalArgumentException notAValidSniName) {
                        // e.g. a name with underscores: connect without SNI rather than fail.
                    }
                }
                ssl.startHandshake();
                Certificate[] chain = ssl.getSession().getPeerCertificates();
                if (chain.length == 0 || !(chain[0] instanceof X509Certificate leaf)) {
                    return new Result(host, port, null, "El servidor no presentó un certificado X.509");
                }
                return new Result(host, port, leaf, null);
            }
        } catch (Exception e) {
            return new Result(host, port, null, describe(e));
        }
    }

    private static String describe(Exception e) {
        String type = e.getClass().getSimpleName();
        return switch (type) {
            case "SocketTimeoutException" -> "Tiempo de espera agotado";
            case "ConnectException" -> "Conexión rechazada";
            case "UnknownHostException" -> "Host desconocido";
            case "NoRouteToHostException" -> "Sin ruta al host";
            case "SSLHandshakeException", "SSLException" -> "No responde TLS (" + e.getMessage() + ")";
            default -> type + (e.getMessage() == null ? "" : ": " + e.getMessage());
        };
    }

    private static final class InventoryOnlyTrustManager implements X509TrustManager {
        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType) {
            // Not used: the scanner never acts as a server.
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType) {
            // Intentionally accept: we only read the certificate, no data is exchanged.
        }

        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return new X509Certificate[0];
        }
    }
}
