# DOX — filestore-servlet/src/main/java/hu/blackbelt/osgi/filestore/servlet/utils

Files in this area. One row per source file.

| File | Purpose |
|---|---|
| `CorsProcessor.java` | CORS handling for the servlets: preflight evaluation, allowed origin/headers/methods, response headers. |
| `UnsafeConfigurationWarnings.java` | `check(servletPath, tokenRequired, corsAllowOrigin, corsAllowCredentials)` logs a WARN for `tokenRequired=false`, and for `*` among the allowed origins together with allowed credentials. Shared by upload and download servlet at activation. Only logs; request handling is unchanged. |
