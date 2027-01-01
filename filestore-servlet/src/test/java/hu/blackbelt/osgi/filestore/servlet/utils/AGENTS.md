# AGENTS.md — `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/utils`

Unit tests for the filestore servlet's CORS helper.

| File | Purpose |
| --- | --- |
| `CorsProcessorTest.java` | JUnit 5 test of `CorsProcessor` `process` with Mockito request/response. Preflight with explicit and disallowed origin; wildcard `ALL` request and preflight grant no credentials; explicit origin keeps them; no `Origin`; disallowed method (405). |
