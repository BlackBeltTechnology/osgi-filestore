# DOX — filestore-servlet/src/test/java/hu/blackbelt/osgi/filestore/servlet

| File | Purpose |
|---|---|
| `BlankTokenTest.java` | Empty or blank `X-Token` is a missing token: 403. See JNG-6521. |
| `ContentDispositionTest.java` | Names with Hungarian, macOS-decomposed, Polish, Japanese letters, quotation mark, line break. See JNG-6589. |
| `FileStoreServletSettingsTest.java` | Defaults are those of the OSGi configurations. See JNG-6520. |
| `MultipartLimitsTest.java` | Long accented names work, request with more than 100 parts does not. See JNG-6524. |
| `ServletConfigurationWarningTest.java` | Warnings about unsafe settings (CORS with credentials, no token). |
| `TestSupport.java` | Shared helpers of these tests. |
| `WithoutOsgiTest.java` | Both servlets load without OSGi classes. See JNG-6520. |
