# DOX — filestore-s3/src/test/java/hu/blackbelt/osgi/filestore/s3

Files in this area. One row per source file.

| File | Purpose |
|---|---|
| `GcsS3FileStoreServiceTest.java` | Opt-in (env/.env) test against a real Google Cloud Storage bucket: small, threshold-sized, multipart and empty files, metadata round-trip. |
| `S3EndpointWarningTest.java` | Activates `S3FileStoreService` with a mocked `Config` and reads the log through a logback `ListAppender`: an `http://` endpoint gives one WARN naming the endpoint, `https://` and empty endpoints give none. `s3Client` is created in all cases. No network. |
| `S3FileStoreServiceMultipartWireTest.java` | No-network test that records HTTP requests and pins multipart wire format (empty initiate body, valid namespace, part sizes/order) and failure handling (200 + `<Error>` on complete, abort after a failure, suppressed abort failure, no abort without initiate). |
| `S3FileStoreServiceTest.java` | MinIO-backed integration tests: round-trips, large/multipart/empty files, connectivity. |
