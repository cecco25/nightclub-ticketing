import forge from 'node-forge';
import fs from 'fs';
import console from 'node:console';

const { pki, md } = forge;
const keys = pki.rsa.generateKeyPair(2048);
const cert = pki.createCertificate();
const now = new Date();

cert.publicKey = keys.publicKey;
cert.serialNumber = '01';
cert.validity.notBefore = now;
cert.validity.notAfter = new Date(now.getFullYear() + 1, now.getMonth(), now.getDate());

const attrs = [{ name: 'commonName', value: 'localhost' }];
cert.setSubject(attrs);
cert.setIssuer(attrs);
cert.setExtensions([{ name: 'basicConstraints', cA: true }]);
cert.sign(keys.privateKey, md.sha256.create());

fs.writeFileSync('localhost.pem', pki.certificateToPem(cert));
fs.writeFileSync('localhost-key.pem', pki.privateKeyToPem(keys.privateKey));

console.log('✓ Certificati generati: localhost.pem, localhost-key.pem');
