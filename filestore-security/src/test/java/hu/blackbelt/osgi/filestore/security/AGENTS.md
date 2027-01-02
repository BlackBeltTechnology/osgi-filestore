# AGENTS.md — `filestore-security/src/test/java/hu/blackbelt/osgi/filestore/security`

Tests of the download-token issuer and validator (JWS, HS512) for the filestore security module.

| File | Purpose |
| --- | --- |
| `DefaultTokenIssuerTest.java` | Tests `DefaultTokenIssuer`. Default `expirationTime` gives 1440 minutes between `iat` and `exp`. `expirationTime` 0 gives no `exp` claim. Warns once when `expirationTime` is 0 and stays silent at 1440. Uses `LogCapture`. |
| `DefaultTokenValidatorTest.java` | Tests `DefaultTokenValidator` expiry with `cfg` and `downloadToken(Integer)`, which signs HS512 tokens with `SECRET`. A token expired 30 s ago passes with `expirationTime` 30; 120 s ago is rejected. Missing `exp` is rejected at 1440 and accepted at 0. Null token returns null. |
| `TestSupport.java` | Shared helpers. `config(Class, Map)` builds an annotation proxy that falls back to annotation defaults. `keyProvider(String)` builds a key provider from a secret. `inject` sets a private field up the class hierarchy. `LogCapture` captures log events. |
| `WithoutOsgiTest.java` | Test `validatorAcceptsOnlyTokensOfTheSameKeyIssuerAndAudience`, built without OSGi. Rejects tokens with another key, issuer or audience prefix, a download token parsed as upload token, and a token without `exp` when expiration is set. |
