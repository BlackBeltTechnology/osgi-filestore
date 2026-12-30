## Context

Part of feature: **karaf45-jakarta-runtime**

## Upstream Changes

## Upstream Module Changes

### cxf-jaxrs-application-manager

**API Surface:**

- `src/main/java/hu/blackbelt/jaxrs/CxfServerManager.java: public void startApplication(final Long applicationId, final Application application, final Bundle registeringBundle, final List<Object> providers)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: public class BundleDelegatingClassLoader extends ClassLoader`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/BundleDelegatingClassLoader.java: public Bundle getBundle()`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: public void bundleChanged(BundleEvent event)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: public Object load(ClassLoader cl, Bus b)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CXFExtensionBundleListener.java: public Extension cloneNoObject()`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: public class CxfOsgiActivator implements BundleActivator`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: public void start(BundleContext context)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/CxfOsgiActivator.java: public void stop(BundleContext context)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: public void removedService(ServiceReference<HttpService> reference, HttpService service)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: public void modifiedService(ServiceReference<HttpService> reference, HttpService service)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/HttpServiceTrackerCust.java: public HttpService addingService(ServiceReference<HttpService> reference)`

- `src/main/java/hu/blackbelt/jaxrs/osgi/ServletExporter.java: @Override`

- `src/main/java/hu/blackbelt/jaxrs/osgi/ServletExporter.java: public void updated(Dictionary properties) throws ConfigurationException`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public class CxfServerManagerTest`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void setUp() throws Exception`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public Bus getBus()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void tearDown()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void usesBundleThatRegisteredTheApplication()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void usesBundleOfApplicationClassWhenServiceIsAlreadyUnregistered()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public void keepsBundleOnRestart()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public Map<String, Object> getProperties()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public String get()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: public Bundle getBundle()`

- `src/test/java/hu/blackbelt/jaxrs/CxfServerManagerTest.java: @Override`


**Files changed:** 27

- `AGENTS.md`

- `CHANGELOG.md`

- `README.md`

- `examples/echo/Echo.java`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/application-management/spec.md`

- `.../specs/cxf-server/spec.md`

- `.../specs/providers/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`

- `.../hu/blackbelt/jaxrs/ApplicationManager.java`

- `.../java/hu/blackbelt/jaxrs/ApplicationStore.java`

- `.../java/hu/blackbelt/jaxrs/CxfServerManager.java`

- `.../java/hu/blackbelt/jaxrs/ServerManager.java`

- `.../hu/blackbelt/jaxrs/SharedProviderStore.java`

- `.../jaxrs/application/BasicApplication.java`

- `.../jaxrs/osgi/BundleDelegatingClassLoader.java`


### karaf-features


**Files changed:** 20

- `AGENTS.md`

- `karaf-features-apache-arrow/pom.xml`

- `.../src/main/feature/feature.xml`

- `karaf-features-common/pom.xml`

- `karaf-features-common/src/main/feature/feature.xml`

- `karaf-features-eclipse-emf/pom.xml`

- `karaf-features-google/pom.xml`

- `karaf-features-google/src/main/feature/feature.xml`

- `karaf-features-jackson/pom.xml`

- `.../src/main/feature/feature.xml`

- `karaf-features-jasperreports/pom.xml`

- `karaf-features-jxls/pom.xml`

- `.../src/main/feature/feature.xml`

- `karaf-features-xdocreport/pom.xml`

- `.../src/main/feature/feature.xml`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### mapper


**Files changed:** 10

- `AGENTS.md`

- `README.md`

- `.../blackbelt/mapper/itest/CoercerServiceTest.java`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/features/spec.md`

- `.../specs/mapper-itest/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### openapi-generator-cxf-jaxrs-client-osgi-ds

**API Surface:**

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public class JakartaOutputTest`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public static final TemporaryFolder OUTPUT = new TemporaryFolder()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public static void generate()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public void generatedFilesDoNotUseOldApis()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public void generatedCodeUsesJakarta()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public void generatedPomTargetsCxf4()`


**Files changed:** 17

- `AGENTS.md`

- `README.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/codegen/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`

- `.../codegen/JavaCXFClientOsgiDsCodegen.java`

- `.../resources/JavaJaxRS/cxf/osgi/ds/api.mustache`

- `.../JavaJaxRS/cxf/osgi/ds/api_test.mustache`

- `.../resources/JavaJaxRS/cxf/osgi/ds/model.mustache`

- `.../cxf/osgi/ds/modelServiceActivator.mustache`

- `.../resources/JavaJaxRS/cxf/osgi/ds/pojo.mustache`

- `.../resources/JavaJaxRS/cxf/osgi/ds/pom.mustache`

- `.../hu/blackbelt/openapi/JakartaOutputTest.java`


### osgi-asciidoc-converter


**Files changed:** 8

- `AGENTS.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/itest/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### osgi-configuration-mapper

**API Surface:**

- `src/test/java/hu/blackbelt/configuration/mapper/DefaultTemplatedConfigSetTest.java: public void init() throws IOException, InvalidSyntaxException, InterruptedException`


**Files changed:** 12

- `AGENTS.md`

- `CONTRIBUTING.md`

- `README.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/configuration-mapper/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`

- `src/main/bindings/SkipElementProperties.xjc`

- `.../OsgiTemplatedConfigurationSetHandler.java`

- `.../mapper/DefaultTemplatedConfigSetTest.java`


### java-embedded-compiler


**Files changed:** 22

- `AGENTS.md`

- `CONTRIBUTING.md`

- `README.md`

- `java-embedded-compiler-ecj/pom.xml`

- `.../compiler/ecj/EclipseCompilerUtilTest.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../src/test/resources/jakarta.ws.rs-api-4.0.0.jar`

- `.../src/test/resources/javax.ws.rs-api-2.1.1.jar`

- `java-embedded-compiler-jdt/pom.xml`

- `.../api/filemanager/JdtCompilerUtilTest.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../rest/northwind/services/CategoryInfo.java`

- `.../src/test/resources/jakarta.ws.rs-api-4.0.0.jar`

- `.../src/test/resources/javax.ws.rs-api-2.1.1.jar`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/integration-tests/spec.md`


### osgi-email


**Files changed:** 14

- `AGENTS.md`

- `README.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/integration-tests/spec.md`

- `.../specs/karaf-features/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `osgi-email-itest/pom.xml`

- `.../src/test/resources/test-features.xml`

- `osgi-email-karaf-features/pom.xml`

- `.../src/main/feature/feature.xml`

- `pom.xml`



## Module: osgi-filestore

### Module Architecture (from AGENTS.md)

# OSGi FileStore - Project Documentation

## Project Overview


**Repository:** BlackBeltTechnology/osgi-filestore
**License:** Apache License 2.0
**Java Version:** 21
**Build System:** Maven 3.8.x with Felix Bundle Plugin (OSGi) and Karaf Maven Plugin

1. Provides a unified `FileStoreService` API for blob-based file storage with pluggable backends (RDBMS, filesystem, S3)
2. Runs as OSGi bundles in Apache Karaf, using Declarative Services for dependency injection and configuration
3. Includes HTTP servlets for file upload/download with multipart support, CORS, and configurable size limits
4. Offers JWT-based security for token-validated uploads and downloads using jose4j
5. Provides a custom OSGi URL stream handler so files can be accessed via `protocol:fileId` URLs

## Code Instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## Directory Structure

```
osgi-filestore/
├── filestore-api/           # Core FileStoreService interface
├── filestore-filesystem/    # Filesystem storage backend
├── filestore-rdbms/         # RDBMS storage backend (Spring JDBC + Liquibase)
├── filestore-s3/            # S3 cloud storage backend
├── filestore-servlet/       # Upload & Download HTTP servlets
├── filestore-security-api/  # Token/JWT interfaces (TokenValidator, TokenIssuer)
├── filestore-security/      # JWT implementation using jose4j
├── filestore-urlhandler/    # OSGi URL stream handler
├── mime-api/                # MimeTypeResolver interface
├── mime-impl/               # MIME implementation (Apache Sling)
├── features/                # Karaf feature definitions (feature.xml)
├── kar/                     # Karaf archive packaging
├── filestore-itest/         # Integration tests (Pax Exam + Karaf)
├── filestore-reports/       # JaCoCo coverage aggregation
└── .github/workflows/       # CI/CD pipelines
```

## Core Modules

### API Layer

| Module | Type | Purpose |
|--------|------|---------|
| `filestore-api/` | Interface | Defines `FileStoreService` — the central contract for put/get/exists/metadata operations on files identified by UUID strings |
| `mime-api/` | Interface | Defines `MimeTypeResolver` for extension↔MIME type mapping |
| `filestore-security-api/` | Interface | Defines `TokenValidator`, `TokenIssuer`, `Token<Claim>`, `UploadClaim`, `DownloadClaim` for JWT-based access control |

### Implementation Layer

| Module | Type | Purpose |
|--------|------|---------|
| `filestore-filesystem/` | OSGi Bundle | Stores files on disk in nested 2-char directories with `.properties` sidecar metadata files. Configurable root dir (default: `~/file-store`) |
| `filestore-rdbms/` | OSGi Bundle | Stores files in a `FILESTORE` database table (LONGBLOB). Uses Spring JDBC, Liquibase for schema, Guava cache for metadata (10k entries, 10-min TTL) |
| `filestore-s3/` | OSGi Bundle | S3 cloud storage backend |
| `mime-impl/` | OSGi Bundle | MIME type resolution using Apache Sling Commons MIME |
| `filestore-security/` | OSGi Bundle | JWT token creation and validation using jose4j. `DefaultTokenValidator` and `DefaultTokenIssuer` |

### Integration Layer

| Module | Type | Purpose |
|--------|------|---------|
| `filestore-servlet/` | OSGi Bundle | `UploadServlet` (multipart POST with progress tracking) and `DownloadServlet` (GET with Content-Disposition). CORS support, configurable size limits, optional token enforcement |
| `filestore-urlhandler/` | OSGi Bundle | Registers a custom URL protocol handler so files can be accessed as `protocol:uuid-filename` URLs within OSGi |

### Packaging & Testing

| Module | Type | Purpose |
|--------|------|---------|
| `features/` | Karaf Feature | Defines modular Karaf features: `filestore-base`, `filestore-filesystem`, `filestore-rdbms`, `filestore-s3`, `filestore-servlet`, `filestore-security`, `filestore-full` |
| `kar/` | Karaf Archive | Packages features into a deployable `.kar` file |
| `filestore-itest/` | Integration Test | Boots a Karaf container via Pax Exam and tests OSGi service wiring end-to-end |
| `filestore-reports/` | Reports | Aggregates JaCoCo code coverage across modules |

## Technology Stack

### Core Technologies
- **OSGi** Core 6.0.0 + Declarative Services 1.3.0 — service registration, DI, configuration
- **Apache Karaf** 4.4.7 — OSGi container and feature deployment
- **Spring JDBC** — database access in RDBMS backend (JdbcTemplate, DefaultLobHandler)
- **Liquibase** — database schema management (via osgi-liquibase)
- **Google Guava** 30.1-jre — LoadingCache for metadata caching
- **jose4j** 0.7.2 — JWT token creation and validation
- **Apache Commons FileUpload** 1.6.0 — multipart HTTP upload parsing
- **Apache Sling Commons MIME** 2.1.8 — MIME type resolution
- **Lombok** 1.18.48 — boilerplate reduction (@Getter, @Setter, @Builder, @Slf4j)

### Build & Quality
- **Maven** 3.8.x (wrapper: `./mvnw`)
- **Felix Maven Bundle Plugin** — generates OSGi bundle manifests
- **JUnit Jupiter** 5.9.1 — unit testing
- **Mockito** 5.25.0 — mocking
- **Hamcrest** 2.2 — assertions
- **Pax Exam** 4.13.5 — OSGi integration testing in Karaf
- **TestContainers** 1.21.1 — PostgreSQL containers for RDBMS tests
- **JaCoCo** 0.8.16 — code coverage
- **SonarQube** — static analysis (runs on develop)

## Build Commands

```sh
# Run all unit tests
mvn clean test

# Full build (compile + test + package + install)
mvn clean install

# Build a single module
mvn clean test -pl filestore-rdbms

# Run a single test class
mvn clean test -pl filestore-rdbms -Dtest=RdbmsFilestoreTest

# Skip integration tests (they require Karaf + Pax Exam)
mvn clean install -pl '!filestore-itest'

# Use Maven wrapper (cross-platform)
./mvnw clean install
```

### Maven Profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Module selection (active by default) |
| `sign-artifacts` | GPG-sign artifacts for release |
| `release-dummy` | Deploy to `/tmp` for local testing |
| `release-judong` | Deploy to Judo Nexus repository |
| `release-central` | Deploy to Maven Central (OSS Sonatype) |
| `generate-github-asciidoc-diagrams` | Generate PlantUML/Ditaa diagrams |
| `update-source-code-license` | Update Apache 2.0 license headers |

## Key Configuration Files

| File | Purpose |
|------|---------|
| `pom.xml` | Root POM — defines all modules, dependency versions, plugin management |
| `features/src/main/feature/feature.xml` | Karaf feature definitions — declares bundles, dependencies, and feature composition |
| `filestore-rdbms/src/main/resources/liquibase/changelog.xml` | Liquibase changelog for RDBMS schema (FILESTORE table) |
| `filestore-rdbms/src/main/resources/config-templates/` | OSGi configuration templates for RDBMS backend |
| `filestore-filesystem/src/main/resources/config-templates/` | OSGi configuration templates for filesystem backend |
| `logback-test.xml` | Shared test logging configuration |
| `.github/workflows/build.yml` | Main CI/CD pipeline |
| `.github/workflows/release.yml` | Manual release trigger |

## Development Environment

**Required:**
- Java 21 JDK (Azul Zulu recommended)
- Maven 3.8.x+
- Git

**For RDBMS tests:**
- Docker (TestContainers starts PostgreSQL automatically)

**For integration tests:**
- Full project must be installed first (`mvn clean install`) before running `filestore-itest`

## Git Workflow

- **Main Branch:** `develop`
- **Versioning:** Semantic versioning — `1.3.1-SNAPSHOT` (CI appends `date_commitId_branch` for develop builds)
- **Branching model:** GitFlow — `develop`, `feature/JNG-xxx`, `release/x.y.z`, `bugfix/JNG-xxx`, `hotfix/JNG-xxx`, `master`
- **Commit policy:** Every commit must reference a JIRA ticket (`JNG-xxx`)

## Important Notes

1. All modules produce OSGi bundles (`<packaging>bundle</packaging>`) — the Felix Bundle Plugin generates `MANIFEST.MF` with proper Import-Package/Export-Package headers
2. OSGi services use `@Component(immediate=true, configurationPolicy=ConfigurationPolicy.REQUIRE)` — they will not activate without OSGi Config Admin configuration
3. The RDBMS backend requires a `DataSource` OSGi service and Liquibase for initial schema setup
4. Metadata caching (Guava LoadingCache) is used by both RDBMS and filesystem backends — cache entries expire after 10 minutes
5. The servlet layer is optional — `FileStoreService` can be used directly as an OSGi service without HTTP
6. Token enforcement (`tokenRequired`) is configurable per servlet — when disabled, files are accessible without JWT
7. The URL handler module allows other OSGi bundles to access files via standard `java.net.URL` using the configured protocol scheme
8. Integration tests boot a full Karaf container — they are slow and should be run after a full `mvn install`

## Related Documentation

- [README.md](README.md) — Project overview, architecture diagrams, and API summary
- [CONTRIBUTING.md](CONTRIBUTING.md) — Development setup, build commands, branching, and submission guidelines
- [.github/CIFLOW.md](.github/CIFLOW.md) — CI/CD pipeline workflow diagrams

## Commands

<!-- Filled from the detected project stack; edit if your commands differ. -->

```bash
mvn -q dependency:go-offline    # install dependencies
mvn test       # run tests
mvn -q package -DskipTests      # build
```

## Discipline Skills

During implementation, invoke the matching `eng-disciplines` skill when a task
signal appears. Skills auto-trigger on natural language, but the implement loop
may never utter the phrase — this table makes the mapping explicit (signals are
observable in the diff / `tasks.md`, not vague intent):

| Task signal (in diff / tasks.md) | Skill |
|---|---|
| touches auth, untrusted input, secrets, webhooks, PII | `security-hardening` |
| spec has a latency/throughput budget, or a large-data / high-traffic path | `performance-optimization` |
| new endpoint, job, external call, or "can't tell what happened in prod" | `observability-instrumentation` |
| non-trivial/irreversible step (migration, public API, cross-boundary) BEFORE it stands | `doubt-driven-review` |
| a bug surfaces mid-implementation | `systematic-debugging` |
| runtime state opaque, `console.log` insufficient | `node-inspect-debugger` |
| feature works + tests pass but the implementation feels heavy | `code-simplification` |

The end gates (`code-review`, `code-quality`) remain unchanged and run at completion before commit.

<!-- dox-doctrine -->

## DOX doctrine

Per-turn DOX doctrine — the kb-first READ discipline and the directory `AGENTS.md`
WRITE discipline — is injected by the `pi-dashboard-kb-extension`. Tune it in
`.pi/dashboard/knowledge_base.json` under the `doctrine` key (`inject`, `write`).


## Design

## Context

The largest and riskiest step of the Java 25 work. It is done on Java 21, so that it can be released and used on its own.

## Goals / Non-Goals

**Goals:** the same application behaviour on Karaf 4.5, proven by the same tests.
**Non-Goals:** supporting `javax` and `jakarta` applications in one container.

## Decisions

**D1 One coordinated branch.** All modules move on one feature branch in rank order. Merging half of it would leave `develop` without a working platform. Pull requests merge upstream first, in one session.

**D2 Mechanical conversion first.** One commit per module contains only the scripted package change. Manual fixes follow in separate commits, so that reviewers can skip the first one. The script is `convert-jakarta.py`. Run on all 39 modules on 2026-12-30 it left two places for a manual change, and a second run changed nothing. It also removes the CXF features from `test-features.xml`: the tests of the model modules install them without need, and do not start on Karaf 4.5 with them.

**D3 Convert three APIs only.** `javax.ws.rs`, `javax.servlet` and `javax.xml.bind` become `jakarta`. The trial ran with everything else on `javax`: `annotation`, `inject`, `mail`, `json`, `validation`, `transaction`. OSGi `Import-Package` ranges, SCR descriptors, `feature.xml` files, templates (`*.hbs`) and string literals are converted too.

**D4 Old JAXB for libraries.** A library that needs `javax.xml.bind` gets it from the ServiceMix bundles, as in the trial. docx4j is the known open case (finding F13).

**D5 No maintenance of the old line.** Decided by Robert Csakany on 2026-12-30: no support for the old Karaf, so there are no maintenance branches. Published `javax` releases stay available, but get no fixes. Because of that, `develop` must stay releasable until all pull requests are ready: they are merged together, and the last release before the merge is named in the migration guide. The 18 modules whose published result changes get the next major version. The 20 script-only modules and `judo-meta-jsl` change only their tests and keep their version, because a new major version of a model would force everything that uses it to be rebuilt.

**D6 JNG-6488 step 3 comes first.** Guice 6 and Guava 33 change the same Karaf features. JNG-6488 is done.

**D7 One variant.** Only the Jakarta variant is published, no `javax` twin per release. `guice-cxf` and `guice-jetty` move to CXF 4 and Jetty 12 together with the rest, coordinated with `standalone-guice-runtime`, which is developed at the same time.

**D9 What the script alone is enough for.** Tried on JDK 21 with the published versions of the other modules: 20 modules build and pass their tests after the script. In 17 of them the log confirms Karaf 4.5.1. `judo-meta-query` and `mapper` pass, but keep no Karaf log. `judo-rdbms-schema` has no test in Karaf. `osgi-email`, `judo-tatami` and `judo-meta-jsl` need more, see their module tasks.

**D10 CXF features belong to `karaf-features`.** All other feature files for third-party libraries are there. The repository is `mvn:hu.blackbelt.karaf.features/apache-cxf-features/${karaf-features-version}/xml/features`; it replaces `mvn:org.apache.cxf.karaf/apache-cxf/...` and needs `jackson-features` next to it. The feature names stay the same, but only the ones JUDO uses exist.

**D11 Branch versions.** The local build uses the snapshots of the other modules, but CI uses the versions in `pom.xml`. After each group of ranks, the `<name>-version` properties of the next modules are set to the versions published from this branch (`..._feature_JNG_6548_Karaf45Jakarta`). Otherwise their CI runs with the old `develop` versions and fails. The release after the merge replaces them.

**D8 Known start problem.** Starts of Northwind sometimes stall, also on Karaf 4.4 (JNG-6526). A stalled start is repeated and counted, not treated as a failure of this change.

## Risks / Trade-offs

- Spring stays on 5.3, which gets no free updates any more. Spring 6 needs Jakarta transactions, but Pax TransX is still `javax`.
- PostgreSQL, the reference projects, frontends and performance were not part of the trial.
- Missing `Import-Package` changes only show at runtime. Integration tests must start every feature, not only compile.
- 39 modules on one branch drift from `develop`. The branch should be short-lived.

## Batch run

JDK 21. Expect stops: this change is not mechanical everywhere.

