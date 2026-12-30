# DOX — filestore-urlhandler/src/main/java/hu/blackbelt/osgi/filestore/urlhandler

Files in this area. One row per source file.

| File | Purpose |
|---|---|
| `FileStoreUrlConnection.java` | `URLConnection` reading a file's stream, length, content type and date from a `FileStoreService`. |
| `FileStoreUrlStreamHandler.java` | OSGi `URLStreamHandlerService` mapping `protocol:fileId` URLs to `FileStoreUrlConnection`; registered by each backend. Parsing is in `LocalFileStoreUrlStreamHandler`. See JNG-6520. |
| `LocalFileStoreUrlStreamHandler.java` | Same URLs without OSGi classes; a service created by constructor gives it to its URLs. Parses id: UUID 8-4-4-4-12 (RDBMS store) or text before first `-`. See JNG-6520. |
