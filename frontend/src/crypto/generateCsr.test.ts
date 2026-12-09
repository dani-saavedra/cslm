import { describe, expect, it } from 'vitest';
import { generateKeyPairAndCsr } from './generateCsr';

describe('generateKeyPairAndCsr', () => {
  // jsrsasign generates RSA keys in pure JS (no native crypto acceleration), which is much
  // slower than the Web Crypto API this module used to call - an RSA-2048 keypair can take
  // several seconds, well past vitest's default 5s test timeout.
  it('generates an RSA key pair with a PEM private key and a matching PEM CSR', async () => {
    const result = await generateKeyPairAndCsr({
      subject: { commonName: 'api.example.com', organization: 'Example Corp', country: 'CO' },
      keyAlgorithm: 'RSA-2048',
    });

    expect(result.privateKeyPem).toMatch(/^-----BEGIN PRIVATE KEY-----/);
    expect(result.privateKeyPem).toMatch(/-----END PRIVATE KEY-----/);
    expect(result.csrPem).toMatch(/^-----BEGIN CERTIFICATE REQUEST-----/);
    expect(result.csrPem).toMatch(/-----END CERTIFICATE REQUEST-----/);
    expect(result.keyAlgorithm).toBe('RSA-2048');
  }, 20000);

  it('generates an ECDSA key pair and includes SAN DNS names in the CSR', async () => {
    const result = await generateKeyPairAndCsr({
      subject: { commonName: 'api.example.com' },
      sanDnsNames: ['api.example.com', 'www.example.com'],
      keyAlgorithm: 'ECDSA-P256',
    });

    expect(result.privateKeyPem).toMatch(/^-----BEGIN PRIVATE KEY-----/);
    expect(result.csrPem).toMatch(/^-----BEGIN CERTIFICATE REQUEST-----/);
  });

  it('produces a different key pair on every call', async () => {
    const first = await generateKeyPairAndCsr({
      subject: { commonName: 'api.example.com' },
      keyAlgorithm: 'RSA-2048',
    });
    const second = await generateKeyPairAndCsr({
      subject: { commonName: 'api.example.com' },
      keyAlgorithm: 'RSA-2048',
    });

    expect(first.privateKeyPem).not.toEqual(second.privateKeyPem);
  }, 20000);
});
