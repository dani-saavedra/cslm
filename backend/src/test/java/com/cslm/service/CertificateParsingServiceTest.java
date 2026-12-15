package com.cslm.service;

import com.cslm.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Covers the H-06 remediation: a certificate's PEM is parsed as real X.509 before it's
// accepted, instead of being stored as opaque text.
class CertificateParsingServiceTest {

    // A throwaway self-signed test certificate (CN=test.cslm.example.com), not tied to any
    // real system - generated solely for this test.
    private static final String VALID_PEM = """
            -----BEGIN CERTIFICATE-----
            MIIDADCCAeigAwIBAgIUbxJ3dM83X68IQe4js1oLbDPum+8wDQYJKoZIhvcNAQEL
            BQAwIDEeMBwGA1UEAwwVdGVzdC5jc2xtLmV4YW1wbGUuY29tMB4XDTI2MTIxNTAx
            MDQyNVoXDTI3MTIxNTAxMDQyNVowIDEeMBwGA1UEAwwVdGVzdC5jc2xtLmV4YW1w
            bGUuY29tMIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAu+esIrCdGSRm
            ismvIgUcDspA1fElK2n7IPLJHLgAlNVFQ8yh44nwcfNbLXfXdANUFOfbzN9iCiyD
            Xk4ISCuQFi92+vZ+VOIFArxBAyhv0F3a8LugwP5d6xd2dhEstlCVxMP2oUv2zqmA
            sbQYPGZly+HRwYpCmkF93pgPWWFAD5R5UZeykBtlzPL0NOxTdUTLhJmBbjAMAFna
            RmS4uqIaR6ZntlhTVmhQ4EuCdI5RM1snnhVj+3KS0QASxhxwBnP13rR92R7Kiu26
            qDZVY3220/XK+SH5Nh28F3GRPyNG5qlp3sQ0NXf18O6E0C2CDk6rEXocmQLDLMZ9
            N03ed455/QIDAQABozIwMDAdBgNVHQ4EFgQUwiKwkNyjrISMRlcnuosmvzoDdZMw
            DwYDVR0TAQH/BAUwAwEB/zANBgkqhkiG9w0BAQsFAAOCAQEAV7rsELt5P7SOBqYi
            jJCSVbtdb3Iyn6Y5lX+2Krm7SZob7pIhr5UmJgkd/3rzAovh7FcOWFxYhcmZ1PFL
            SQOWEJLhSw55K5D++KqBeP9weE6EW3tK9iLyWu4pBKgCkKVQBCyU+noxi/q/dmkB
            hPMH2+xX6RhBd99btOxKzpWceofiCBA/yS4uYeu+y6WcxZv7GiKi+1nSA3F8SxwE
            rw8cFsYZvohXM0SU41OCISN4MiBjLitleEUYpjGcfvFs6/ejUHA6TYjZuRJaCKKx
            r9YMvsOICh/FwmNBVhBNH0UrkgOiAIKBEi3MtwdJW/0SqHAbS+nrJXeyyYVWGc51
            99iEFQ==
            -----END CERTIFICATE-----
            """;

    private final CertificateParsingService service = new CertificateParsingService();

    @Test
    void normalizesAValidX509Pem() {
        String normalized = service.validateAndNormalizePem(VALID_PEM);

        assertThat(normalized).startsWith("-----BEGIN CERTIFICATE-----");
        assertThat(normalized).endsWith("-----END CERTIFICATE-----\n");
    }

    @Test
    void returnsNullOrBlankUnchanged() {
        assertThat(service.validateAndNormalizePem(null)).isNull();
        assertThat(service.validateAndNormalizePem("  ")).isEqualTo("  ");
    }

    @Test
    void rejectsContentThatIsNotAnX509Certificate() {
        assertThatThrownBy(() -> service.validateAndNormalizePem("not a certificate, just some text"))
                .isInstanceOf(BadRequestException.class);
    }
}
