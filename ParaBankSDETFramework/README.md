# ParaBank SDET Automation Framework

A Java-based banking test automation capstone for the ParaBank demo application, built with Selenium WebDriver, Playwright Java, REST Assured, JDBC, TestNG and Maven. The primary full-stack scenarios are customer registration, savings account creation and transfer between a customer's accounts. Additional customer modules include authentication, account overview/details, bill payment, transaction search, loan requests and contact updates.

## Test results (18 December 2026)

| Execution | Tests | Passed | Failed | Errors | Skipped |
|---|---:|---:|---:|---:|---:|
| Full local suite, including known defects | 211 | 201 | 10 | 0 | 0 |
| Filtered regression | 155 | 155 | 0 | 0 | 0 |
| Selected headless suite | 6 | 6 | 0 | 0 | 0 |
| Chrome / Edge / Firefox smoke (each) | 1 | 1 | 0 | 0 | 0 |

The full run intentionally includes open defect-detection tests and therefore returned BUILD FAILURE. The filtered regression returned BUILD SUCCESS. Counts represent TestNG invocations, including data-provider rows, rather than unique logical checks. The 46 other invocations omitted from the filtered run may correspond to CurrencyUtilsTest; this group mapping remains to be verified. See the defect register for actual observations and proposed banking-rule expectations.

## Prerequisites

- Java 21 and Maven
- Docker Desktop running
- Chrome (Edge and Firefox for compatibility smoke)
- Playwright's matching Chromium and headless shell installed
- Local ParaBank HSQLDB endpoint available on port 9001

## Run the local banking application

If the containers already exist, start them rather than creating duplicates:

```cmd
docker start parabank
docker start parabank-db-proxy
docker ps
```

For a fresh local installation:

```cmd
docker run -d --name parabank -p 127.0.0.1:8080:8080 parasoft/parabank:latest
docker run -d --name parabank-db-proxy --link parabank:bank -p 127.0.0.1:9001:9001 alpine/socat TCP-LISTEN:9001,fork,reuseaddr TCP:bank:9001
```

Wait until the application responds. Use local synthetic users only; supply credentials required by the configured environment using the framework's CredentialProvider configuration (do not commit actual passwords). The local demo HSQLDB uses its default local-only configuration. Do not expose its port externally.

- UI: http://localhost:8080/parabank/index.htm
- API: http://localhost:8080/parabank/services/bank
- JDBC: `jdbc:hsqldb:hsql://127.0.0.1:9001/parabank`

Install Chromium for the Playwright Java version pinned in pom.xml:

```cmd
mvn exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.classpathScope=test -Dexec.args="install chromium"
```

## Execute tests

Run from the Maven project root.

```cmd
mvn test -Dsurefire.suiteXmlFiles=suites/testng-smoke.xml -Denv=local -Dbrowser=chrome
mvn test -Dsurefire.suiteXmlFiles=suites/testng-regression.xml -Denv=local -Dbrowser=chrome
```

For cross-browser smoke:

```cmd
mvn test -Dsurefire.suiteXmlFiles=suites/testng-smoke.xml -Denv=local -Dbrowser=edge
mvn test -Dsurefire.suiteXmlFiles=suites/testng-smoke.xml -Denv=local -Dbrowser=firefox
```

Known-defect suite (expected failures while findings remain open; separate execution not independently verified):

```cmd
mvn test -Dsurefire.suiteXmlFiles=suites/testng-known-defects.xml -Denv=local -Dbrowser=chrome
```

## Framework and evidence

- Maven Java test sources under `src/test/java/com/parabank/`
- Selenium UI tests: `tests/ui`; REST Assured: `tests/api`; Playwright: `tests/playwright`; JDBC: `tests/database`; utilities: `tests/unit`
- Reusable Page Objects, driver lifecycle, configuration, synthetic test data and credential handling
- Suite XMLs in `suites/`; test resources in `src/test/resources/`
- ExtentReports: `target/extent-reports/ParaBankExtentReport.html`
- Logs: `target/logs/parabank-automation.log`
- Surefire result XMLs: `target/surefire-reports/`
- Failure screenshots: `target/screenshots/` and `target/playwright-screenshots/`

Archive reports, logs and screenshots outside `target/` before another Maven clean/test run. The submission documentation workbook includes manual designs, traceability, the defect register and the full-run automation inventory. Do not publish credentials or raw pages containing them.

## Scope notes

The Docker deployment uses HSQLDB 2.7.4, not MySQL; JDBC validation uses the actual Customer, Account and Transaction tables. Separate beneficiary management and statement export are not implemented in the tested flow. The broader PDF mentions OTP, salary eligibility, MySQL and Jenkins; these are not claimed as validated. The three-browser result covers smoke, not a full regression on each browser. GitHub Actions configuration is prepared but not yet verified on GitHub. Formal accessibility, UX and security audits remain incomplete. Manual test case designs are not independently executed manual evidence.

This is a demo application for training, not a production banking certification.
