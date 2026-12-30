## MODIFIED Requirements

### Requirement: Multipart File Upload

The `UploadServlet.doPost(...)` SHALL accept multipart HTTP POST requests parsed via `org.apache.commons.fileupload.FileUpload`, which reads the `jakarta.servlet` request through `JakartaUploadContext`. Each received `FileItem` SHALL be stored using `fileStoreService.put(InputStream, fileName, contentType)`. The response SHALL be JSON with structure `{"files":[...], "finished":"ok"}` where each file entry contains `field`, `id`, `name`, `url`, `ctype`, and `size`. If a `TokenIssuer` is available, each file entry SHALL additionally include a `token` field containing a download token with claims `FILE_ID`, `FILE_NAME`, `FILE_SIZE`, `FILE_MIME_TYPE`, and `CONTEXT`.

#### Scenario: Successful single file upload without token enforcement
- **GIVEN** `UploadServlet` is activated with `tokenRequired = false` and `TokenValidator` is bound
- **WHEN** a multipart POST request is sent containing one file field `avatar` with name `photo.jpg`, content type `image/jpeg`, and size 10240 bytes
- **THEN** the response status is 200, content type is `application/json`, and the body contains `{"files":[{"field":"avatar-0","id":"<uuid>","name":"photo.jpg","url":"<accessUrl>","ctype":"image/jpeg","size":10240,"token":"<jwt>"}],"finished":"ok"}`

#### Scenario: Upload with MIME type validation from upload token
- **GIVEN** `UploadServlet` is activated with `tokenRequired = true`, and the `X-Token` header contains a valid upload token with `UploadClaim.FILE_MIME_TYPE_LIST = "image/png,image/jpeg"`
- **WHEN** a multipart POST is sent with a file of content type `application/pdf`
- **THEN** the file entry in the response JSON contains an `error` field indicating invalid MIME type, and the file is not stored in the filestore

### Requirement: Servlet Registration and Deactivation

Both `UploadServlet` and `DownloadServlet` SHALL be `jakarta.servlet` servlets. They SHALL register themselves with the Pax Web `HttpService` (`org.ops4j.pax.web.service.http.HttpService`) at the configured `servletPath` during `@Activate` via `httpService.registerServlet(servletPath, this, initParams, null)`. The `initParams` dictionary SHALL contain `servlet-name` set to `"UploadServlet-<servletPath>"` or `"DownloadServlet-<servletPath>"` respectively. On `@Deactivate`, they SHALL call `httpService.unregister(servletPath)`.

#### Scenario: Servlet registers at configured path
- **GIVEN** `UploadServlet.Config` with `servletPath = "/api/upload"`
- **WHEN** the component is activated
- **THEN** `httpService.registerServlet("/api/upload", this, {"servlet-name": "UploadServlet-/api/upload"}, null)` is called

#### Scenario: Servlet unregisters on deactivation
- **GIVEN** `DownloadServlet` was activated with `servletPath = "/api/download"`
- **WHEN** the component is deactivated
- **THEN** `httpService.unregister("/api/download")` is called

#### Scenario: Servlets start on Karaf 4.5
- **GIVEN** Karaf 4.5 with the feature `filestore-full` and a configuration for both servlets
- **WHEN** a file is uploaded and downloaded over HTTP
- **THEN** the downloaded content equals the uploaded content

### Requirement: Use without OSGi
`UploadServlet` and `DownloadServlet` SHALL have a public constructor with all dependencies and settings. An instance created with it SHALL behave like the OSGi component with the same settings. The settings are in `FileStoreServletSettings` with the defaults of the OSGi configuration, except that a token is required by default. The caller mounts the servlets.

#### Scenario: No OSGi classes
- **WHEN** the servlets are created in an application that has no OSGi, Pax Web and `javax.servlet` classes
- **THEN** loading and creating them SHALL succeed
