# AGENTS.md — `filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet`

Tests of the filestore upload and download servlets: token handling, multipart limits, configuration warnings and defaults.

| File | Purpose |
| --- | --- |
| `BlankTokenTest.java` | Parameterized `uploadIsRefused` and `downloadIsRefused` for null, empty and blank tokens. Expects 403 and no `FileStoreService` call. The mocked validators return empty tokens for blank text. See JNG-6521. |
| `ContentDispositionTest.java` | Tests the header that `ContentDisposition` builds for file names with Hungarian, macOS-decomposed, Polish and Japanese letters, a quotation mark and a line break. See JNG-6589. |
| `FileStoreServletSettingsTest.java` | Checks that `FileStoreServletSettings` defaults equal the annotation defaults of `UploadServlet.Config` and `DownloadServlet.Config`, except `tokenRequired`: asserted true here, `default false` in both. Key `cors_prefligthErrorStatus` keeps a typo from the config name. Count check adds a hard-coded `+ 2`, which the javadoc says covers `servletPath` and `tokenRequired`. See JNG-6520. |
| `MultipartLimitsTest.java` | Tests `UploadServlet` multipart limits. A 255-character name of two-byte letters with `.docx` is accepted, 20 files are accepted, and 5000 parts are refused with 400 and a message containing "more than 100 parts". See JNG-6524. |
| `ServletConfigurationWarningTest.java` | Checks that `UploadServlet` and `DownloadServlet` log one WARN when `tokenRequired` is false, or when `cors.allowOrigin` is `*` with `cors.allowCredentials`. Silent for safe settings. Uses `LogCapture` and an `HttpService` mock. |
| `TestSupport.java` | Servlet-module helpers: `config`, `inject`, `activate`, which calls the one-argument `activate` method reflectively, and `LogCapture` on the root logger. |
| `WithoutOsgiTest.java` | Loads `FileStoreServletSettings`, `UploadServlet`, `DownloadServlet` and the API types in a class loader that hides `org.osgi.`, `org.ops4j.pax.` and `javax.servlet.`. Builds both servlets with default settings. See JNG-6520. |
