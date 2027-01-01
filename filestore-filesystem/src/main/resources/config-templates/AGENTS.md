# AGENTS.md — `filestore-filesystem/src/main/resources/config-templates`

Factory-configuration templates for the filesystem filestore, read by the configurator.

| File | Purpose |
| --- | --- |
| `hu.blackbelt.osgi.filestore.filesystem.FileSystemFileStoreService-default.template` | Default config for `FileSystemFileStoreService`: `protocol = ${fileStoreProtocol ! "store"}`, so `protocol` defaults to `store`. |
| `hu.blackbelt.osgi.filestore.filesystem.FileSystemFileStoreService.xml` | Configurator mapping for `FileSystemFileStoreService`. Factory PID `default` applies when `fileStoreType == "filesystem"`. |
