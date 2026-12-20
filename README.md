# 🎵 Spotify API Test Automation Framework

[![Spotify API Tests](https://github.com/bsuranjit/spotify-api-automation/actions/workflows/api-tests.yml/badge.svg)](https://github.com/bsuranjit/spotify-api-automation/actions)

This project is the expanded successor to my 2024 framework, [RestAssuredTestngFramework](https://github.com/bsuranjit/RestAssuredTestngFramework). It was rebuilt in December 2026 with retries, JSON Schema contract tests, WireMock tests and a Java 21 upgrade.

> REST API automation framework built from scratch using Java 21, REST Assured, and TestNG — tested against the **live Spotify Web API** (17 test executions) plus 5 deterministic WireMock mock tests, with automated OAuth2 token management, parallel execution, JSON Schema contract testing, Allure reporting, Docker containerization, and dual CI/CD integration (Jenkins + GitHub Actions).

---

## 📋 Table of Contents
- [Overview](#overview)
- [Tech Stack](#tech-stack)
- [Framework Architecture](#framework-architecture)
- [Key Features](#key-features)
- [Engineering Challenges & Solutions](#️-engineering-challenges--solutions)
- [Project Structure](#project-structure)
- [Design Patterns](#design-patterns)
- [Test Scenarios](#test-scenarios)
- [Mock Tests (WireMock)](#mock-tests-wiremock)
- [How to Run Locally](#how-to-run-locally)
- [Docker](#docker)
- [CI/CD Pipelines](#cicd-pipelines)
- [Test Reports](#test-reports)
- [Known Limitations & Next Steps](#known-limitations--next-steps)
- [Author](#author)

---

## Overview

This framework automates REST API testing for the [Spotify Web API](https://developer.spotify.com/documentation/web-api/) — a real-world, OAuth2-protected production API. It was designed and built from scratch to demonstrate API test automation practices including automated token management, reusable request specifications, POJO-based serialization with builders, thread-safe parallel execution, contract testing, secure reporting, Docker containerization, and pipeline-as-code CI/CD on both self-hosted (Jenkins) and cloud-hosted (GitHub Actions) systems.

**Latest build results:**
```
Tests run: 17 | Failures: 0 | Errors: 0 | Skipped: 0   (15 active test methods, one data-driven and run 3 times, + 1 excluded known-issue method)
BUILD SUCCESS — ~20 seconds (Docker) / ~31 seconds (Jenkins) / ~30 seconds (GitHub Actions)

Mock suite (WireMock): Tests run: 5 | Failures: 0 | Errors: 0 | Skipped: 0
BUILD SUCCESS — ~15 seconds test time (local) / ~30 seconds (GitHub Actions job)
```

---

## Tech Stack

| Tool | Version | Purpose |
|------|---------|---------|
| Java | 21 (Temurin / OpenJDK) | Core language |
| Maven | 3.9 | Build & dependency management |
| REST Assured | 5.5.0 | API automation DSL |
| JSON Schema Validator | 5.5.0 | Contract testing |
| TestNG | 7.10.2 | Test framework, data providers & parallel execution |
| Jackson Databind | 2.18.12 | JSON serialization / deserialization |
| Lombok | 1.18.34 | Getters, setters, builders, `toString` |
| Datafaker | 2.4.0 | Dynamic test data generation (maintained successor of JavaFaker) |
| WireMock (standalone) | 3.13.2 | Local mock server for deterministic retry and error-path tests |
| Allure (TestNG + REST Assured) | 2.29.0 | Test reporting with request/response attachments |
| AspectJ | 1.9.22.1 | Allure `@Step` support |
| Maven Surefire | 3.5.2 | Test runner (`testng.xml` by default, `testng-mock.xml` with `-Dtestng.suite`) |
| Docker | `maven:3.9-eclipse-temurin-21` base image | Containerized test execution |
| Jenkins | Declarative `Jenkinsfile` | Self-hosted CI/CD pipeline |
| GitHub Actions | `api-tests.yml` workflow | Cloud-hosted CI/CD pipeline |
| IntelliJ IDEA | – | IDE |

---

## Framework Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    TEST LAYER                           │
│        PlaylistTest.java · PlaylistItemsTest.java       │
│   (Business-readable tests, extend BaseTest:            │
│    shared helpers + ThreadLocal cleanup)                │
└──────────────────────┬──────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────┐
│               APPLICATION API LAYER                     │
│                PlaylistApi.java                         │
│      (Facade: hides HTTP details from test logic)       │
└──────────┬───────────────────────────┬──────────────────┘
           │                           │
┌──────────▼───────────┐  ┌────────────▼────────────────┐
│     API LAYER        │  │        POJO LAYER            │
│  RestResource.java   │  │  Playlist / Owner / Tracks   │
│  SpecBuilder.java    │  │  AddItemsRequest / ItemUri   │
│  TokenManager.java   │  │  RemoveItemsRequest          │
│  Route.java          │  │  Error / InnerError          │
│  StatusCode.java     │  │  (Lombok @Builder models)    │
└──────────┬───────────┘  └─────────────────────────────┘
           │
┌──────────▼───────────────────────────────────────────┐
│                  UTILS LAYER                          │
│   ConfigLoader | PropertyUtils | FakerUtils |         │
│   TestData                                            │
│   (Config management, test data, utilities)           │
└───────────────────────────────────────────────────────┘
```

---

### CI/CD & Execution Flow

The diagram below shows the end-to-end execution flow — from a GitHub push through to the Allure report. The project runs on **two independent CI/CD systems**:

```mermaid
graph TD
    GH[📦 GitHub Repository] -->|Push triggers workflow| GA[☁️ GitHub Actions]
    GH -->|Polled every 5 min| J[⚙️ Jenkins Pipeline - Jenkinsfile]
    GA -->|mvn -B clean test on GitHub-hosted runner| D
    J -->|Compile + Test stages on self-hosted server| D

    subgraph D[🧪 Test Execution]
        TS[TestNG Suite - testng.xml\n5 parallel threads]
        TS --> PA[PlaylistApi\nApplication Layer - Facade Pattern]
        PA --> RR[RestResource\nHTTP methods + retry on 429/5xx]
        RR --> SB[SpecBuilder\nReusable Request Setup]
        PA --> TM[🔐 TokenManager\nShared OAuth2 token cache]
        TM -->|Renews token before expiry| RR
    end

    SB -->|GET / POST / PUT / DELETE| SPOT[🎵 Spotify Web API\napi.spotify.com]
    SPOT -->|JSON Response| POJO[POJO Layer\nJackson Deserialization]
    POJO -->|Assert results| RESULT[✅ Test Results\n17/17 PASS]
    RESULT -->|Generate| AR[📊 Allure Report\nSteps + Request/Response]

    style GH fill:#24292e,color:#fff
    style J fill:#2E75B6,color:#fff
    style GA fill:#2088FF,color:#fff
    style D fill:#1D9E75,color:#fff
    style SPOT fill:#1DB954,color:#fff
    style TM fill:#C0392B,color:#fff
    style AR fill:#1D9E75,color:#fff
    style RESULT fill:#1D9E75,color:#fff
```

**Flow summary:**
- **GitHub push** → triggers GitHub Actions immediately; Jenkins detects the new commit by polling GitHub every 5 minutes
- **GitHub Actions** → runs `mvn -B clean test` on a GitHub-hosted Ubuntu runner, credentials injected from GitHub Secrets
- **Jenkins** → runs the declarative `Jenkinsfile` (Compile and Test stages) on a self-hosted Windows server, credentials from the Jenkins credentials store
- **Docker** → provides a consistent, reproducible execution environment on any machine
- **TokenManager** → automatically renews the OAuth2 token shortly before it expires (no manual intervention)
- **Parallel execution** → `testng.xml` runs test methods on 5 threads, with unique test data and per-thread cleanup
- **Allure** → generates a visual report with each step and every request/response attached

---

## Key Features

### ✅ Automated OAuth2 Token Management
The `TokenManager` class caches the access token along with its expiry time (`expires_in` minus a 300-second safety buffer) and renews it *before* it expires by sending a refresh-token POST request to the Spotify token endpoint — without any manual intervention. `getToken()` is `static synchronized`, so when tests run in parallel only one thread renews and the others reuse the fresh token.

```
Flow: getToken() → token near expiry? → POST /api/token (refresh_token grant) → Cache new token + expiry → API Call
```

### ✅ Thread-Safe Parallel Execution
`testng.xml` runs test methods in parallel on 5 threads. Tests that need a playlist create their own independent test data with Datafaker, and `BaseTest` keeps a `ThreadLocal` list of created playlists so each thread cleans up only its own data — even when a test fails.

### ✅ Independent, Self-Cleaning Tests
No test depends on fixed data or on another test. Each test creates what it needs, and an `@AfterMethod(alwaysRun = true)` hook removes it afterwards, so tests can run in any order and the Spotify account stays clean.

### ✅ Targeted Retry for Rate Limiting and Gateway Errors
`RestResource` retries only **429 Too Many Requests** and the temporary gateway errors **502, 503 and 504**, up to 2 times, and logs every retry. For 429 it waits exactly as long as the server's `Retry-After` header asks (and fails fast if that is over 30 seconds); otherwise it backs off 1 second, then 2. All other client errors (400, 401, 403, 404) are never retried, so real failures always surface.

### ✅ JSON Schema Contract Testing
The `GET /playlists/{id}` response is validated against a JSON Schema (`schemas/playlist-schema.json`) that checks required fields, data types, allowed values and URI format.

### ✅ Deterministic Mock Tests with WireMock
A separate suite of 5 WireMock tests verifies behavior that can't be triggered on demand against the live API: retrying after `502` responses, waiting for `Retry-After` on `429`, failing fast when `Retry-After` is above 30 seconds, and never retrying a `404`. It runs without Spotify credentials.

### ✅ Reusable REST Assured Specifications
`SpecBuilder.java` provides centralized `RequestSpecification` and `ResponseSpecification` objects built with REST Assured's builders. Base URIs come from configuration, and the token endpoint uses a separate specification that never logs credentials.

### ✅ POJO-Based Serialization with Builders
Request bodies and responses are mapped to Java POJOs with Jackson. Lombok's `@Builder` creates readable requests:

```java
Playlist playlist = Playlist.builder()
        .name(generateName())
        .description(generateDescription())
        .isPublic(false)
        .build();
```

### ✅ Positive, Negative & Auth Coverage
The suite covers playlist CRUD, playlist items, list endpoints, contract and response-time checks, error handling (400, 404) and authentication (invalid token, missing token, data-driven invalid tokens on PUT).

### ✅ Secure Allure Reporting
Allure reports show each `@Step` and attach every request and response through the `AllureRestAssured` filter. Real access tokens never appear in step parameters, and neither the console logs nor the Allure attachments contain the `Authorization` header — it is also blacklisted in REST Assured's log configuration as a safety net.

### ✅ Dual CI/CD as Code
Both pipelines live in the repository: a GitHub Actions workflow and a declarative `Jenkinsfile`. Credentials come from GitHub Secrets and the Jenkins credentials store, with zero secrets committed to source control.

---

## ⚙️ Engineering Challenges & Solutions

Building a framework against a live third-party API surfaces real-world problems that tutorials never cover. Here are the main challenges encountered and how each was resolved:

### 1. The "Token Expiry" Bottleneck

**Challenge:** The Spotify Web API requires OAuth2 authentication, and access tokens expire after an hour. Hardcoding tokens or refreshing them manually breaks any CI/CD or scheduled run.

**Solution:** A `TokenManager` keeps **one shared, class-level token cache** for the whole run. Before each request, `getToken()` checks the cached expiry (with a 300-second buffer) and, if needed, renews the token through the refresh-token grant — so tests are never interrupted. If renewal fails, the error message includes the real HTTP status and Spotify's response instead of a generic message.

```
Flow: getToken() → expiry check → (if near expiry) refresh via /api/token → Fresh Token → API Call → ✅ Pass
```

---

### 2. Adapting to Spotify's February 2026 API Changes

**Challenge:** Spotify renamed its playlist track endpoints from `/playlists/{id}/tracks` to `/playlists/{id}/items`, and documented the old endpoints as removed.

**Solution:** Before adding the playlist items tests, I checked Spotify's changelog and migration guide and wrote the tests (add, remove, insert at position) against the new `/items` endpoints, including the new request body format for removing items.

---

### 3. Finding an API Inconsistency

**Challenge:** The GET and UPDATE tests failed with `Expected: <false> but: was <true>` on the playlist's `public` field.

**Solution:** Investigation showed that Spotify's `POST` response reports a newly created private playlist as private, but a later `GET` reports the same playlist as public — a product-side inconsistency, not a framework bug. Visibility is now verified only on the create response. The issue is tracked by a dedicated test, `getShouldReturnSameVisibilityAsCreate`, in a TestNG group `known-issue` that `testng.xml` excludes from the normal run. Run on its own, it currently fails as expected; consistently passing results would indicate the behavior may have been resolved, and the check could then move back into the main suite.

---

### 4. Intermittent 502 Errors Under Parallel Load

**Challenge:** After enabling 5 parallel threads, about 1 in 8 runs failed with a `502 Bad Gateway` from Spotify, in a different test each time.

**Solution:** I measured the failure rate over repeated runs, confirmed it was a transient server-side error, and added a targeted retry in `RestResource` for 429/502/503/504 only, with backoff, `Retry-After` support and logging. After the fix, 10 consecutive runs passed. All other client errors are never retried. The retry reduces transient failures, but it could also mask an intermittent server defect, so every retry is logged and stays visible in the build output.

**Trade-off:** retrying a non-idempotent `POST` is not fully safe. If Spotify created a playlist or added items and *then* returned a 502, the retry repeats the operation: a duplicate playlist would not be cleaned up, and duplicate items would make the test fail. I kept the retry for `POST` because the observed 502s were on playlist creation and removing it would bring the flakiness back; the stricter alternative is to retry 5xx only for idempotent methods (`GET`, `PUT`, `DELETE`) and 429 for all methods.

---

### 5. Keeping Secrets Out of Logs, Reports and Images

**Challenge:** Credentials can leak in many places: console logs, report parameters, request attachments and Docker images.

**Solution:**
- The token endpoint specification logs only method, URI and status — never the client secret, refresh token or access token.
- A review of the Allure report showed the real access token in a `@Step` parameter; the API layer was restructured so real tokens never pass through a reported step.
- The console logs and Allure request attachments were checked and contain no `Authorization` header (REST Assured adds the OAuth2 token after logging). The header is also blacklisted in REST Assured's `LogConfig`, so its value would be hidden even if it were added another way.
- The Docker image was inspected and initially contained `config.properties` because of a misnamed ignore file; after fixing `.dockerignore`, the image was verified to contain no credentials, and secrets are passed only at runtime.
- Jenkins masks credential values in the console output.

---

### 6. Running the Same Code on Four Execution Platforms

**Challenge:** Local runs, Docker, Jenkins and GitHub Actions all provide credentials differently.

**Solution:** `ConfigLoader` (a Singleton) looks up each value in order — system property → environment variable → local `config.properties` → default — so the same code runs unchanged everywhere.

| Execution platform | Tests | Result | Typical Time |
|---|---|---|---|
| Local (IntelliJ / Maven) | 17/17 | ✅ PASS | ~17s (tests, parallel) |
| Docker Container | 17/17 | ✅ PASS | ~18–20s |
| Jenkins CI/CD | 17/17 | ✅ PASS | ~31s |
| GitHub Actions | 17/17 | ✅ PASS | ~30s |
| Local, mock suite (WireMock) | 5/5 | ✅ PASS | ~15s (tests, sequential) |
| GitHub Actions, mock job (no secrets) | 5/5 | ✅ PASS | ~30s |

*Times vary from run to run depending on network latency to the Spotify API and runner load. Switching from sequential to parallel execution reduced local test time from about 25 seconds to about 17 seconds.*

---

### 7. A New Playlist Not Yet Showing in "My Playlists"

**Challenge:** `newPlaylistShouldAppearInMyPlaylists` failed about 1 in 5 runs with `Expected: a collection containing "<id>" but: was empty`. The playlist had been created successfully, but Spotify's `GET /me/playlists` list did not include it yet.

**Solution:** I reran the suite several times to confirm it was a timing issue rather than a code defect (it passed 4 of 5 runs). Spotify's playlist list is **eventually consistent**: it can lag a moment behind a newly created playlist, especially while other parallel tests are creating and deleting playlists. Instead of adding a fixed `Thread.sleep()`, which would slow down every run, the test now **polls** the list up to 5 times, 1 second apart, and stops as soon as the playlist appears. It usually appears on the first attempt, so there is no added delay. If it never appears, the test still fails with the same clear assertion message, so a real defect is not hidden. After the fix, 5 consecutive runs passed.

```
Flow: create playlist → GET /me/playlists → found? ✅ done : wait 1s and retry (max 5) → assert
```

---

## Project Structure

```
spotify-api-automation/
├── .github/
│   └── workflows/
│       └── api-tests.yml
├── src/
│   └── test/
│       ├── java/
│       │   └── com/suranjit/spotify/
│       │       ├── api/
│       │       │   ├── RestResource.java
│       │       │   ├── Route.java
│       │       │   ├── SpecBuilder.java
│       │       │   ├── StatusCode.java
│       │       │   ├── TokenManager.java
│       │       │   └── applicationapi/
│       │       │       └── PlaylistApi.java
│       │       ├── mock/
│       │       │   ├── MockBaseTest.java
│       │       │   ├── PlaylistMockTest.java
│       │       │   └── RetryMockTest.java
│       │       ├── pojo/
│       │       │   ├── AddItemsRequest.java
│       │       │   ├── Error.java
│       │       │   ├── InnerError.java
│       │       │   ├── ItemUri.java
│       │       │   ├── Owner.java
│       │       │   ├── Playlist.java
│       │       │   ├── RemoveItemsRequest.java
│       │       │   └── Tracks.java
│       │       ├── tests/
│       │       │   ├── BaseTest.java
│       │       │   ├── PlaylistItemsTest.java
│       │       │   └── PlaylistTest.java
│       │       └── utils/
│       │           ├── ConfigLoader.java
│       │           ├── FakerUtils.java
│       │           ├── PropertyUtils.java
│       │           └── TestData.java
│       └── resources/
│           ├── allure.properties
│           ├── config.properties.example
│           └── schemas/
│               └── playlist-schema.json
├── .dockerignore
├── .gitignore
├── Dockerfile
├── Jenkinsfile
├── pom.xml
├── testng-mock.xml
└── testng.xml
```

> Note: `config.properties` (real credentials) is `.gitignore`'d and `.dockerignore`'d, so it is never committed or copied into the Docker image. Copy `config.properties.example` to `config.properties` and fill in your own values to run locally.

---

## Design Patterns

### Facade Pattern — `PlaylistApi`
Tests call business-level methods and never deal with URLs, tokens or HTTP details:
```java
PlaylistApi.post(playlist);
PlaylistApi.get(playlistId);
PlaylistApi.update(playlistId, updatedPlaylist);
PlaylistApi.addItems(playlistId, request);
PlaylistApi.removeItems(playlistId, RemoveItemsRequest.of(trackUri));
```

### Builder Pattern — `SpecBuilder` and POJOs
`SpecBuilder` uses REST Assured's `RequestSpecBuilder` and `ResponseSpecBuilder`:
```java
new RequestSpecBuilder()
    .setConfig(LOG_SAFE_CONFIG)   // Authorization header blacklisted in logs
    .setBaseUri(ConfigLoader.getInstance().getBaseUri())
    .setBasePath(BASE_PATH)
    .setContentType(ContentType.JSON)
    .addFilter(new AllureRestAssured())
    .log(LogDetail.ALL)
    .build();
```
Request POJOs use Lombok's `@Builder` (see `Playlist.builder()` above).

### Singleton Pattern — `ConfigLoader`
A private constructor and a `synchronized getInstance()` ensure configuration is loaded once and shared by every test.

### Shared token cache — `TokenManager`
`TokenManager` stores the access token and its expiry in static fields, so the whole test run shares one token. `getToken()` is `static synchronized`, so only one thread renews an expiring token while the others reuse it.

---

## Test Scenarios

| Test | Type | HTTP Method | Expected Status |
|------|------|-------------|----------------|
| `shouldBeAbleToCreatePlaylist` | Positive | POST | 201 Created |
| `shouldBeAbleToGetPlaylist` | Positive | GET | 200 OK |
| `shouldBeAbleToUpdatePlaylist` (verified by reading back) | Positive | PUT + GET | 200 OK |
| `newPlaylistShouldAppearInMyPlaylists` | Positive (list) | GET `/me/playlists` | 200 OK |
| `getPlaylistShouldMatchJsonSchema` | Contract | GET | 200 OK + schema |
| `getPlaylistShouldRespondWithinTwoSeconds` | Latency check | GET | 200 OK in < 2s |
| `shouldBeAbleToAddItemsToPlaylist` | Positive | POST `/items` | 201 Created |
| `shouldBeAbleToRemoveItemFromPlaylist` | Positive | DELETE `/items` | 200 OK |
| `shouldBeAbleToAddItemAtSpecificPosition` | Positive | POST `/items` | 201 Created |
| `shouldNotBeAbleToCreatePlaylistWithoutName` | Negative | POST | 400 Bad Request |
| `shouldNotBeAbleToAddInvalidItem` | Negative | POST `/items` | 400 Bad Request |
| `shouldNotBeAbleToGetNonExistentPlaylist` | Negative | GET | 404 Not Found |
| `shouldNotBeAbleToCreatePlaylistWithInvalidToken` | Auth | POST | 401 Unauthorized |
| `shouldNotBeAbleToCreatePlaylistWithoutToken` | Auth | POST | 401 + `WWW-Authenticate: missing_token` |
| `shouldNotBeAbleToUpdatePlaylistWithInvalidToken` (data-driven, 3 tokens) | Auth | PUT | 401 Unauthorized |

**Known issue (excluded from the normal run):** `getShouldReturnSameVisibilityAsCreate` checks that `GET` returns the same visibility as the create response. It is in the TestNG group `known-issue` and currently fails because of Spotify's inconsistency (see Engineering Challenges, point 3).

---

## Mock Tests (WireMock)

The live suite proves the framework works against the real Spotify API, but some behavior can't be triggered there on demand — you can't make Spotify return a `502` or a `429` when a test needs one. A separate WireMock suite covers those cases.

| Test | What WireMock returns | What the test verifies |
|------|----------------------|------------------------|
| `getPlaylistFromMockServer` | `200` with a stubbed playlist | The framework calls the mock server with the token from the mocked token endpoint |
| `createPlaylistRetriesAfterTwo502s` | `502`, `502`, then `201` | Exactly 3 requests: the retry recovers from transient gateway errors |
| `rateLimitWaitsForRetryAfterThenSucceeds` | `429` with `Retry-After: 1`, then `200` | The retry waits at least 1 second before trying again |
| `rateLimitWithLongRetryAfterFailsFast` | `429` with `Retry-After: 120` | Only 1 request: the 30-second limit makes the test fail fast instead of hanging |
| `notFoundIsNotRetried` | `404` | Only 1 request: client errors are never retried |

**How it works:** `MockBaseTest` starts WireMock on a free port and sets `BASE_URI` and `ACCOUNT_BASE_URI` as system properties. Because `ConfigLoader` checks system properties first, the existing `PlaylistApi`, `RestResource`, `SpecBuilder` and `TokenManager` call WireMock without any code changes. The token endpoint is stubbed with a fake token, so no real credentials are needed.

**Why a separate run:** the mock tests change system properties, and `TokenManager` caches the token in a shared static field. Running both suites in the same JVM could mix mock and live settings, so each suite runs in its own Maven run.

```bash
mvn clean test                                   # live suite (17 tests, needs Spotify credentials)
mvn clean test -Dtestng.suite=testng-mock.xml    # mock suite (5 tests, no credentials needed)
```

In GitHub Actions, both suites run as separate jobs; the mock job has no access to Spotify secrets.

---

## How to Run Locally

### Prerequisites
- Java 21
- Maven 3.9+
- Spotify Developer account with app credentials

### Configuration
`ConfigLoader` reads each value from a system property, then an environment variable, then `src/test/resources/config.properties`:
```
CLIENT_ID=your_spotify_client_id
CLIENT_SECRET=your_spotify_client_secret
REFRESH_TOKEN=your_refresh_token
USER_ID=your_spotify_user_id
GRANT_TYPE=refresh_token
```
The base URIs default to `https://api.spotify.com` and `https://accounts.spotify.com` and can be overridden with `BASE_URI` and `ACCOUNT_BASE_URI`.

> ⚠️ Never hardcode credentials. Copy `src/test/resources/config.properties.example` to `config.properties` for local runs, or supply the values as system properties / environment variables.

### Run live API tests
```bash
mvn clean test
```

### Run the mock tests (no Spotify credentials needed)
```bash
mvn clean test -Dtestng.suite=testng-mock.xml
```

### Generate and open the Allure report
```bash
mvn clean test
mvn allure:serve
```

---

## Docker

Run the entire test suite inside a Docker container — a consistent, reproducible execution environment on any machine.

### Prerequisites
- [Docker Desktop](https://www.docker.com/products/docker-desktop) installed and running

### Build the image
```bash
docker build -t spotify-api-automation .
```
The `Dockerfile` copies `pom.xml` and downloads dependencies before copying the source code, so dependency layers are cached between builds.

### Run tests
```bash
docker run --rm --env-file src/test/resources/config.properties spotify-api-automation
```

### Expected output
```
Tests run: 17, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Why Docker?
- ✅ The same Java, Maven and dependencies on any OS — Windows, Mac, Linux
- ✅ No environment setup required on new machines
- ✅ Clean, isolated container for every run (`--rm`)
- ✅ No credentials inside the image — passed only at runtime
- ✅ Ready for cloud CI/CD environments

---

## CI/CD Pipelines

This project runs on **two independent CI/CD systems**, both defined as code in the repository.

### Jenkins (self-hosted)
Defined in the declarative [`Jenkinsfile`](Jenkinsfile). Runs on a local Windows Jenkins server:
- JDK 21 and Maven from Jenkins tool configuration
- **Compile** and **Test** stages
- credentials from the Jenkins credentials store, masked in the console output
- JUnit results published for trend tracking, Allure results archived
- polls GitHub for new commits every 5 minutes

```
GitHub Push → Jenkins polls → Compile → Test (5 parallel threads) → BUILD SUCCESS
```

### GitHub Actions (cloud-hosted)
Defined in [`.github/workflows/api-tests.yml`](.github/workflows/api-tests.yml). Runs on every push and pull request to `main`, and on demand:

The workflow has two jobs that run in parallel:

```
GitHub Push / PR ─┬─ Mock tests (WireMock) → mvn -B clean test -Dtestng.suite=testng-mock.xml  (no secrets)
                  └─ Live API tests        → mvn -B clean test                                 (Spotify secrets)
```

**Workflow runs:** [View latest runs →](https://github.com/bsuranjit/spotify-api-automation/actions)

```yaml
- name: Run tests
  env:
    CLIENT_ID: ${{ secrets.CLIENT_ID }}
    CLIENT_SECRET: ${{ secrets.CLIENT_SECRET }}
    REFRESH_TOKEN: ${{ secrets.REFRESH_TOKEN }}
    USER_ID: ${{ secrets.USER_ID }}
  run: mvn -B clean test
```
Each job uploads its Surefire and Allure results as a separate build artifact (`mock-test-reports` and `test-reports`) on every run, even when tests fail.

---

## Test Reports

Allure reports include an overview, each test's steps, every request and response attached, and a timeline that shows the parallel threads.

```bash
mvn clean test
mvn allure:serve
```

---

## Known Limitations & Next Steps

- Playlist creation and cleanup use `POST /users/{id}/playlists` and `DELETE /playlists/{id}/followers`. Both work for this app today, but Spotify's documentation lists `POST /me/playlists` and `DELETE /me/library` as their replacements, so migrating them is the next step.
- The live suite runs against the real Spotify API, so a Spotify outage fails the live job. Retry and error-handling rules are covered separately by the WireMock suite, which doesn't depend on Spotify.
- The framework runs on four execution platforms but targets a single application environment (Spotify's production API); there is no separate test or staging environment.
- The response-time test is a single latency check, not performance testing. Load and stress testing would need a dedicated tool such as JMeter or Gatling.
- Retried `POST` requests can create duplicates if Spotify processed the original request before returning a 5xx (see Engineering Challenges, point 4).
- Known issue: Spotify's `GET` returns a private playlist as public. Tracked by the excluded `known-issue` test.

---

## Author

**Suranjit Biswas**
- GitHub: [@bsuranjit](https://github.com/bsuranjit)
- LinkedIn: [linkedin.com/in/suranjit-biswas-21932b216](https://linkedin.com/in/suranjit-biswas-21932b216)
- Email: biswassuranjit76@gmail.com

---

## License

This project is open source and available under the [MIT License](LICENSE).
