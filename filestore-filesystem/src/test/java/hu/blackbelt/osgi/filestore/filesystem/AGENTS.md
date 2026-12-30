# DOX — filestore-filesystem/src/test/java/hu/blackbelt/osgi/filestore/filesystem

Files in this area. One row per source file.

| File | Purpose |
|---|---|
| `FileSystemFileStoreServiceTest.java` | JUnit 5 put/get round-trips with null mime/filename and illegal/null id cases. |
| `FileSystemFileStoreServiceWithoutOsgiTest.java` | Constructor use: put, access URL opens without registered protocol, files found after restart. See JNG-6520. |
