# AGENTS.md — `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet/utils`

Unit tests for the filestore servlet's CORS helper.

| File | Purpose |
| --- | --- |
| `CorsProcessorTest.java` | JUnit 5 test of `CorsProcessor.builder()...process(request, response, ...)`. Covers preflight with an explicit origin, a disallowed origin, wildcard `ALL` with and without credentials, a request without `Origin`, and a disallowed method (405). Uses Mockito mocks for request and response. |
