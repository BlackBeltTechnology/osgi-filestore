# AGENTS.md — `mime-impl/src/main/resources/config-templates`

Default configuration template for the filestore MIME type resolver.

| File | Purpose |
| --- | --- |
| `hu.blackbelt.osgi.filestore.mime.impl.DefaultMimeTypeResolver-default.template` | Template for the `DefaultMimeTypeResolver` configuration. `defaultMimeType` falls back to `application/octet-stream`. `mimeTypeByUrl` maps a URL regex containing `documentDownload` and `type=PDF` to `application/pdf`. Syntax is ${name ! "default"}, with a default after the bang. |
