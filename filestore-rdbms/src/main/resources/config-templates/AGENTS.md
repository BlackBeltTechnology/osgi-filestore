# AGENTS.md — `filestore-rdbms/src/main/resources/config-templates`

Factory-configuration templates for the RDBMS filestore and its Liquibase executor.

| File | Purpose |
| --- | --- |
| `hu.blackbelt.osgi.filestore.rdbms.RdbmsFileStoreLiquibaseExecutor-default.template` | Default config for `RdbmsFileStoreLiquibaseExecutor`: `dataSource.target` from `defaultDataSourceName`, `protocol` defaults to `store`, `table` defaults to `filestore`. |
| `hu.blackbelt.osgi.filestore.rdbms.RdbmsFileStoreLiquibaseExecutor.xml` | Configurator mapping for `RdbmsFileStoreLiquibaseExecutor`. Applies when `fileStoreType == "rdbms" && executeLiquibase == "true"`. Header comment reads "JUDO framework RDBMS filestore". |
| `hu.blackbelt.osgi.filestore.rdbms.RdbmsFileStoreService-default.template` | Default config for `RdbmsFileStoreService` with the same keys as the executor template. Spacing differs only: `protocol = ` here, `protocol=` there. |
| `hu.blackbelt.osgi.filestore.rdbms.RdbmsFileStoreService.xml` | Configurator mapping for `RdbmsFileStoreService`. Applies when `fileStoreType == "rdbms"`. |
