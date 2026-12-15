# Restful Booker API Automation

A proof of concept for testing the [Restful Booker API](https://restful-booker.herokuapp.com/apidoc/index.html)
with Java, REST Assured, TestNG and Maven.

## Prerequisites

- JDK 17 or newer and Maven available on your `PATH`.
- Network access to the configured API and Maven Central.

Check your installation:

```powershell
java -version
mvn -version
```

## Configuration

Option 1: from the project root, copy the example and edit `.env`:

```powershell
Copy-Item .env.example .env
```

Set `BOOKER_BASE_URI`, `BOOKER_USERNAME` and `BOOKER_PASSWORD` in `.env`.
The public API's demo credentials are listed in the
[CreateToken documentation](https://restful-booker.herokuapp.com/apidoc/index.html#api-Auth-CreateToken).
Option 2: set all three values as environment variables instead; `.env` is
optional. Environment variables take precedence when both sources are present.
For example, in PowerShell:

```powershell
$env:BOOKER_BASE_URI = "https://restful-booker.herokuapp.com"
$env:BOOKER_USERNAME = "<username>"
$env:BOOKER_PASSWORD = "<password>"
```

These settings last for the current terminal session.

Do not commit `.env` or real credentials. The example contains placeholders;
`.gitignore` excludes the local file and Maven's `target` directory.

## Run tests

Run commands from the project root:

```powershell
mvn test
```

Run the booking tests or one test:

```powershell
mvn '-Dtest=BookingTest' test
mvn '-Dtest=BookingTest#shouldCreateBooking' test
```

Check the `Tests run` count as well as `BUILD SUCCESS` to confirm that the
intended tests actually ran.

## Project structure

- `src/test/java/clients/` contains reusable authentication and booking requests.
- `src/test/java/com/portfolio/` contains tests and response assertions.
- `src/test/java/utils/` contains configuration, authentication setup and resource loading.
- `src/test/resources/` contains booking payloads.

## Coverage

The suite covers health check, token creation, booking creation, ID listing,
retrieval, full and partial update, deletion, and filtering by name. Negative
tests cover invalid credentials, unauthenticated PATCH and DELETE requests,
an unknown booking ID, malformed JSON, and a booking missing required fields.
The suite also exercises date filters and a PATCH using Basic authentication.

## Observed API behavior

The following describes the public service observed during testing, not general
REST conventions:

- The [API documentation](https://restful-booker.herokuapp.com/apidoc/index.html#api-Booking-GetBookings)
  describes both date filters as greater than or equal to the supplied date. For
  a booking with check-in `2024-06-01` and checkout `2024-06-10`, the service
  excluded it from a `checkin=2024-06-01` search but included it for
  `checkout=2024-06-11`. The date-filter test characterizes these observed
  responses; it does not assert the documented boundary behavior.
- Invalid credentials returned HTTP 200 with a `Bad credentials` reason.
  Malformed JSON returned HTTP 400, while a booking missing required fields
  returned HTTP 500. These error responses are not specified in the published
  endpoint documentation and may change.

## Limitations

- This is a POC, not exhaustive API coverage. XML and form payloads are not
  currently tested, and the date-filter test covers only selected boundaries.
- The tests call a shared public service that resets periodically. Availability,
  concurrent users, or a reset during a test can affect results.
- Tests attempt to delete the bookings they create, but cleanup can fail if the
  service is unavailable or resets before deletion.

## Continuous integration

The [GitHub Actions workflow](.github/workflows/api-tests.yml) runs `mvn test`
on pushes, pull requests, and manual dispatch, and uploads Surefire reports.
Before running it, add `BOOKER_USERNAME` and `BOOKER_PASSWORD` as repository
secrets in **Settings > Secrets and variables > Actions**. The workflow uses
the public API URL; change it in the workflow if testing another environment.

GitHub does not provide repository secrets to workflows triggered by pull
requests from forks, so the credential check will fail for those runs. Workflow
success also depends on the public service. The workflow has not yet been
verified on GitHub.

## Reports

Maven writes TestNG and Surefire results under `target/surefire-reports/`.
Open `target/surefire-reports/index.html` for the HTML report, or inspect the
text and XML reports in the same directory.

### Allure

With the Allure CLI installed, run these commands from the project root:

```powershell
mvn clean test
allure generate target\allure-results --clean -o target\allure-report
allure open target\allure-report
```

Tests write Allure results to `target/allure-results`, configured in
`src/test/resources/allure.properties`. The report generator must read this
same directory; generating from an empty directory produces a report with
zero tests. `mvn clean` removes previous results and reports under `target`.
Press Ctrl+C to stop the local report server.

Example from a local run on 14 December 2026; results and timings will vary:

![Example TestNG report summary](docs/testng-report-example.png)
