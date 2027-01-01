# DOX — filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet

Files in this area. One row per source file.

| File | Purpose |
|---|---|
| `AbstractUploadListener.java` | Commons-FileUpload `ProgressListener` base: tracks bytes read, percent, cancel/finish/frozen state per session. |
| `Constants.java` | String constants for upload XML response tags and parameter names. Limits `MAX_PARTS` = 100 and `MAX_PART_HEADER_BYTES` = 2048 for commons-fileupload (its default 512 too short for accented 255-char names); `DEFAULT_REQUEST_LIMIT_KB` = 50 MB. |
| `ContentDisposition.java` | Header value of a download: `filename` in Latin-1 (`ő` → `ö`, other characters → base letter or `_`), plus exact `filename*` if it differs or is not ASCII. Order matters: generated frontends before JNG-6589 read only `filename="..."`. See JNG-6589. |
| `DownloadServlet.java` | DS servlet (config REQUIRE): GET by file id with `ContentDisposition`, CORS handling, optional download-token enforcement. Public constructor for use without OSGi; must load without OSGi classes. See JNG-6520. Blank token header is a missing one: 403. See JNG-6521. Registers with Pax Web `HttpService`. See change: karaf45-jakarta-runtime. |
| `FileStoreServletSettings.java` | Settings of both servlets without OSGi. Defaults of the OSGi configurations, but `tokenRequired` is true. See JNG-6520. |
| `HasKey.java` | Small contract exposing `getKeyString()`. |
| `JakartaUploadContext.java` | Adapter: commons-fileupload 1.x `UploadContext` over a `jakarta.servlet` request. See change: karaf45-jakarta-runtime. |
| `UploadAction.java` | `UploadServlet` subclass that stores received multipart items into `FileStoreService` and returns the result (`executeAction`, `removeItem`). |
| `UploadListener.java` | Session-bound `AbstractUploadListener` with a no-data timeout watcher thread. |
| `UploadServlet.java` | DS servlet base: multipart POST parsing, size limits, progress listener, CORS, optional upload-token enforcement, XML status response. Public constructor for use without OSGi; must load without OSGi classes. See JNG-6520. Blank token header is a missing one: 403. See JNG-6521. At most 100 parts, 2048 bytes of headers per part. See JNG-6524. Registers with Pax Web `HttpService`; parses through `JakartaUploadContext`. See change: karaf45-jakarta-runtime. |
| `UploadUtils.java` | Static helpers for session file items, stream copy, item lookup by field/file name, thread-local request. |
