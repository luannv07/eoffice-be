# PKI IMPLEMENTATION REVIEW

## Code evidence
- PdfSigner: Apache PDFBox 3.x + BouncyCastle; SHA256withRSA; CMS detached (PKCS#7) with signer chain; incremental save (saveIncrementalForExternalSigning); visible signature widget; signature field per user.
- Key sizes: CA RSA 3072 (PkiCaService), user RSA 2048 (PkiUserKeystoreService). DocMDP/certification still not verified (approval signature only).
- Comments state approval signature, NOT DocMDP/certification (allows multiple signers).
- PkiUserKeystoreService, PkiCaService present.
- No PdfProcessingServiceImpl class found (prompt reference not present in current code).
- No National Root CA/HSM evidence found; keystore paths configurable via eoffice.pki.*; uploads/keystores present.

## Conclusion
- Implementation evidence exists for PDF digital signature with RSA-2048? Key size not verified in this pass (requires reading full PdfSigner).
- Code implements DocMDP P=1 in signAndCertify* via setCertificationPermissions (TransformMethod=DocMDP, TransformParams P=1, SigFieldLock Action=All).
- Approval signature path (sign*) does not set DocMDP (allows sequential signing).
- Runtime PDF output verification still needed (no signed PDF artifact in repo).
- HSM/National Root CA: no evidence.
