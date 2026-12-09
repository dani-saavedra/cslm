import { KEYUTIL, KJUR } from 'jsrsasign';

// This module never sends the generated key pair anywhere: both PEM strings it returns
// (privateKeyPem, csrPem) live only in the caller's memory, for a one-time local download.
// CSLM's backend never sees - and therefore can never persist - the private key.
//
// Key/CSR generation uses jsrsasign (a pure-JS implementation) rather than the browser's
// native Web Crypto API. Web Crypto's `crypto.subtle` only exists in a "secure context"
// (HTTPS, or http://localhost) - CSLM is meant to also be reachable over plain HTTP on a
// non-localhost host, where `crypto.subtle` would be undefined. The trade-off is that
// NIST FIPS 204 post-quantum signatures (ML-DSA), which Web Crypto added natively, have no
// pure-JS implementation yet and so aren't offered here.

export type KeyAlgorithmChoice = 'RSA-2048' | 'RSA-4096' | 'ECDSA-P256' | 'ECDSA-P384';

export interface CsrSubject {
  commonName: string;
  organization?: string;
  organizationalUnit?: string;
  locality?: string;
  state?: string;
  country?: string;
}

export interface GenerateCsrParams {
  subject: CsrSubject;
  sanDnsNames?: string[];
  keyAlgorithm: KeyAlgorithmChoice;
}

export interface GenerateCsrResult {
  privateKeyPem: string;
  csrPem: string;
  keyAlgorithm: KeyAlgorithmChoice;
}

// jsrsasign expects a slash-prefixed DN string (e.g. "/C=CO/O=Example/CN=example.com"),
// conventionally ordered outer-to-inner: C, ST, L, O, OU, CN.
function buildSubjectDn(subject: CsrSubject): string {
  const parts: string[] = [];
  if (subject.country) parts.push(`C=${subject.country}`);
  if (subject.state) parts.push(`ST=${subject.state}`);
  if (subject.locality) parts.push(`L=${subject.locality}`);
  if (subject.organization) parts.push(`O=${subject.organization}`);
  if (subject.organizationalUnit) parts.push(`OU=${subject.organizationalUnit}`);
  parts.push(`CN=${subject.commonName}`);
  return `/${parts.join('/')}`;
}

function generateKeypair(choice: KeyAlgorithmChoice) {
  switch (choice) {
    case 'RSA-2048':
      return KEYUTIL.generateKeypair('RSA', 2048);
    case 'RSA-4096':
      return KEYUTIL.generateKeypair('RSA', 4096);
    case 'ECDSA-P256':
      return KEYUTIL.generateKeypair('EC', 'secp256r1');
    case 'ECDSA-P384':
      return KEYUTIL.generateKeypair('EC', 'secp384r1');
  }
}

function signatureAlgorithm(choice: KeyAlgorithmChoice): string {
  return choice.startsWith('ECDSA') ? 'SHA256withECDSA' : 'SHA256withRSA';
}

export async function generateKeyPairAndCsr(params: GenerateCsrParams): Promise<GenerateCsrResult> {
  const keypair = generateKeypair(params.keyAlgorithm);

  const ext =
    params.sanDnsNames && params.sanDnsNames.length > 0
      ? [{ subjectAltName: { array: params.sanDnsNames.map((dns) => ({ dns })) } }]
      : undefined;

  const csrPem = KJUR.asn1.csr.CSRUtil.newCSRPEM({
    subject: { str: buildSubjectDn(params.subject) },
    sbjpubkey: keypair.pubKeyObj,
    ext,
    sigalg: signatureAlgorithm(params.keyAlgorithm),
    sbjprvkey: keypair.prvKeyObj,
  });

  const privateKeyPem = KEYUTIL.getPEM(keypair.prvKeyObj, 'PKCS8PRV');

  return {
    privateKeyPem,
    csrPem,
    keyAlgorithm: params.keyAlgorithm,
  };
}

export function downloadTextFile(filename: string, contents: string) {
  const blob = new Blob([contents], { type: 'application/x-pem-file' });
  const url = URL.createObjectURL(blob);
  try {
    const link = document.createElement('a');
    link.href = url;
    link.download = filename;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  } finally {
    URL.revokeObjectURL(url);
  }
}
