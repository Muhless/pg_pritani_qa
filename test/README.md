# Pritani E2E Tests

Selenium + TestNG end-to-end tests for the Pritani app.

## Requirements

- Java 21+
- Maven 3.9+
- Google Chrome
- Running server at `http://127.0.0.1:8001` with `APP_ENV=testing`

## Run

```bash
mvn test
```

Every run resets `db_pritani_test` (`migrate:fresh --seed`, so the demo users are recreated)
before the tests start, via `exec-maven-plugin` → `reset-db.sh`. To skip the reset:

```bash
mvn test -Dskip.db.reset=true
```

Tests create their own data with unique names/NIK values, so skipping the reset is safe too —
but a reset keeps the database predictable.

## Structure

```
src/test/java/id/pritani/e2e/
├── base/BaseTest.java     # browser setup & teardown per test
├── config/Config.java     # BASE_URL & demo credentials
├── pages/
│   ├── BasePage.java      # common page helpers (open, find, click, type, text)
│   ├── LoginPage.java     # page object
│   └── FarmerPage.java    # page object
└── tests/
    ├── LoginTest.java     # test cases
    └── FarmerTest.java    # test cases
```

## Notes

- Browser runs headless Chrome, one fresh instance per `@Test`.
- Implicit wait: 10 seconds.
- Suite is registered in `testng.xml`.
