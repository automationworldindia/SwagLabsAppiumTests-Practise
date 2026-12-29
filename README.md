# SwagLabs Mobile Test Automation Framework

A cross-platform (Android and iOS) UI automation framework for the **Swag Labs** sample app. It uses Appium, Cucumber (BDD) and TestNG in Java, runs on local emulators/simulators or on Sauce Labs, reports through Allure, and is triggered from Jenkins.

## Contents

1. [Tech stack](#1-tech-stack)
2. [Architecture at a glance](#2-architecture-at-a-glance)
3. [Folder structure](#3-folder-structure)
4. [How the code flows](#4-how-the-code-flows)
5. [Key design decisions](#5-key-design-decisions)
6. [Configuration](#6-configuration)
7. [Running the tests](#7-running-the-tests)
8. [Reporting](#8-reporting)
9. [CI with Jenkins](#9-ci-with-jenkins)
10. [Adding a new test](#10-adding-a-new-test)
11. [Current status and known gaps](#11-current-status-and-known-gaps)
12. [Explaining this project in an interview](#12-explaining-this-project-in-an-interview)

---

## 1. Tech stack

| Area | Tool | Version | Role in this project |
|---|---|---|---|
| Language | Java | 17 | All framework and test code |
| Build | Maven (Surefire) | Surefire 3.2.5 | Dependencies and test execution |
| Mobile automation | Appium Java Client | 10.0.0 | Drives the app (UiAutomator2 / XCUITest) |
| BDD | Cucumber JVM | 7.33.0 | Feature files and step definitions |
| Test runner | TestNG | 7.11.0 | Suites, device parameters, parallel runs |
| Dependency injection | PicoContainer | 7.33.0 | Shares data between step classes |
| Test data | Fillo | 1.23 | Queries Excel with SQL-like statements |
| JSON | Jackson | 2.15.2 | Reads device profiles |
| Reporting | Allure | 2.32.0 | Test reports with screenshots |
| Cloud devices | Sauce Labs | EU Central | Remote real and virtual devices |
| CI | Jenkins | - | Scheduled and on-demand runs |

---

## 2. Architecture at a glance

The framework is layered. Each layer talks mainly to the one below it.

```mermaid
flowchart TD
    subgraph CI["CI and execution"]
        J[Jenkinsfile] --> M[Maven Surefire]
        M --> S["TestNG suite XML<br/>device profile + port"]
    end

    subgraph BDD["Test layer"]
        R[TestRunner] --> F[Feature files]
        F --> G[Step definitions]
        H["BaseTest hooks<br/>Before / After"]
    end

    subgraph PO["Page layer"]
        I["Page interfaces<br/>ILoginPage, ICommons"]
        AP[Android pages]
        IP[iOS pages]
        BP[BasePage]
    end

    subgraph CORE["Core layer: src/main"]
        DM[DriverManager]
        ASM[AppiumServiceManager]
        RM[ReportsManager]
        U["Utilities<br/>config, data, gestures"]
    end

    subgraph TARGET["Execution target"]
        L["Local Appium server<br/>emulator / simulator"]
        SL["Sauce Labs<br/>cloud devices"]
    end

    S --> R
    R --> ASM
    R --> H
    H --> DM
    H --> RM
    G --> I
    I -.implemented by.-> AP
    I -.implemented by.-> IP
    AP --> BP
    IP --> BP
    G --> U
    DM --> U
    DM --> L
    DM --> SL
    ASM --> L
```

---

## 3. Folder structure

```text
SwagLabsAppiumTests-Practise/
├── pom.xml                      # Dependencies, Java version, Surefire setup
├── Config.properties            # App details, Appium paths, Sauce settings
├── Jenkinsfile                  # CI pipeline
├── testng.xml                   # Local run: Android + iOS in parallel
├── testng-android.xml           # Sauce Labs: Android real device
├── testng-ios.xml               # Sauce Labs: iOS simulator
└── src/
    ├── main/java/com/swaglabs/tests/        # Reusable core
    │   ├── controller/
    │   │   ├── AppiumServiceManager.java    # Starts/stops local Appium server
    │   │   ├── DriverManager.java           # Creates/quits Android and iOS drivers
    │   │   └── ReportsManager.java          # Screenshots, Sauce pass/fail status
    │   └── utils/
    │       ├── Constants.java               # Central constants from config
    │       ├── PropertyUtils.java           # Loads Config.properties
    │       ├── JsonUtils.java               # Reads device profile values
    │       ├── TestDataUtils.java           # Reads Excel test data
    │       ├── ScenarioContext.java         # Shares data between steps
    │       ├── AndroidGestures.java         # Click and scroll gestures
    │       ├── iOSGestures.java             # Tap, scroll and swipe gestures
    │       ├── PlatformType.java            # ANDROID / IOS enum
    │       └── DateUtils.java               # Timestamps for screenshot names
    └── test/
        ├── java/com/swaglabs/tests/
        │   ├── runner/TestRunner.java       # Cucumber + TestNG entry point
        │   ├── base/
        │   │   ├── BaseTest.java            # Before/After scenario hooks
        │   │   └── BasePage.java            # Common element actions and waits
        │   ├── glue/                        # Step definitions
        │   ├── pages/
        │   │   ├── interfaces/              # Platform-neutral contracts
        │   │   ├── android/                 # Android implementations
        │   │   └── ios/                     # iOS implementations
        │   └── listeners/
        │       └── DeviceAllureListener.java  # Separates results per device
        └── resources/
            ├── features/                    # Gherkin scenarios
            ├── device-profiles/             # One JSON file per device
            ├── data/TestData.xlsx           # One sheet per feature
            ├── apps/                        # APK and iOS app under test
            ├── META-INF/services/           # Registers the Allure listener
            └── allure.properties            # Allure results location
```

**Why two source roots?** `src/main` holds reusable plumbing (drivers, config, utilities). `src/test` holds what is specific to testing this app (runner, hooks, steps, pages).

---

## 4. How the code flows

### 4.1 End-to-end execution

```mermaid
sequenceDiagram
    autonumber
    participant M as Maven
    participant T as TestNG
    participant R as TestRunner
    participant H as BaseTest hooks
    participant D as DriverManager
    participant G as Step definitions
    participant P as Page objects

    M->>T: run suite XML (suiteXmlFile)
    T->>R: BeforeTest(profile, port)
    R->>R: load Config.properties
    opt remote.enable = false
        R->>R: start local Appium server on port
    end
    loop each scenario matching the tag
        R->>H: Before hook
        H->>D: getDriver(profile, port)
        D-->>H: AndroidDriver or IOSDriver
        R->>G: execute Gherkin steps
        G->>P: call page methods
        P-->>G: actions and assertions
        R->>H: After hook
        H->>H: update status, screenshot on failure
        H->>D: killDriver()
    end
    T->>R: AfterTest
    opt remote.enable = false
        R->>R: stop Appium server
    end
```

In words:

1. **Maven** passes the suite file named by `-DsuiteXmlFile` to TestNG.
2. Each `<test>` block in the suite supplies a **device profile** and a **port**.
3. `TestRunner` loads the configuration and, for local runs, starts an Appium server.
4. Cucumber picks the scenarios that match the tag.
5. Before each scenario, `BaseTest` asks `DriverManager` for a driver.
6. Step definitions call page objects, which call Appium through `BasePage`.
7. After each scenario, the Sauce job status is set, a screenshot is attached on failure, and the app and driver are closed.

### 4.2 How a driver is chosen

```mermaid
flowchart TD
    A[Device profile JSON] --> B{platform.name}
    B -->|android| C{remote.enable}
    B -->|ios| D{remote.enable}
    C -->|true| E["AndroidDriver on Sauce Labs<br/>MutableCapabilities + sauce:options"]
    C -->|false| F["AndroidDriver on local Appium<br/>UiAutomator2Options"]
    D -->|true| G["IOSDriver on Sauce Labs<br/>MutableCapabilities + sauce:options"]
    D -->|false| H["IOSDriver on local Appium<br/>XCUITestOptions"]
```

### 4.3 Page Object Model with interfaces

```mermaid
classDiagram
    class BasePage {
        #AppiumDriver DRIVER
        #FluentWait WAIT
        #click(locator)
        #enterText(locator, text)
        #isElementDisplayed(locator)
    }
    class ILoginPage {
        <<interface>>
        +login(user, password)
        +validateErrorMessage(msg)
        +validateNoErrorMessageDisplayed()
    }
    class ICommons {
        <<interface>>
        +validateNavigationToPage(banner)
    }
    BasePage <|-- LoginPage_Android
    BasePage <|-- LoginPage_iOS
    BasePage <|-- Commons_Android
    BasePage <|-- Commons_iOS
    ILoginPage <|.. LoginPage_Android
    ILoginPage <|.. LoginPage_iOS
    ICommons <|.. Commons_Android
    ICommons <|.. Commons_iOS
```

Step definitions hold a reference to the **interface**. The matching implementation is picked at runtime:

```java
if (driver instanceof AndroidDriver) {
    loginPage = new LoginPage_Android(driver);
} else {
    loginPage = new LoginPage_iOS(driver);
}
```

So one feature file and one set of steps serve both platforms.

### 4.4 Data-driven flow

```mermaid
flowchart LR
    A["Feature Examples table<br/>Sheet-Name, Test-Case-Id"] --> B[CommonSteps]
    B --> C["TestDataUtils<br/>Fillo query"]
    C --> D[(TestData.xlsx)]
    C --> E["ScenarioContext<br/>key: DATA"]
    E --> F[LoginSteps]
    F --> G["login(UserName, Password)"]
```

The feature file holds only the **key** (test case ID). The actual values stay in Excel.

`LoginSteps` reads the data in its constructor, so the "System reads data" step must come before the login step.

### 4.5 Example scenario traced through the code

| Gherkin step (`LoginTests.feature`) | Step definition | What happens |
|---|---|---|
| `Given System reads data from sheet ... for ...` | `CommonSteps` | Excel row is stored in `ScenarioContext` |
| `When User logs in with given credentials` | `LoginSteps` | `LoginPage_Android` or `LoginPage_iOS` logs in |
| `Then User validates the banner 'PRODUCTS' is displayed` | `CommonSteps` | `Commons_*` asserts the banner, screenshot attached |

---

## 5. Key design decisions

| Decision | How it is done | Benefit |
|---|---|---|
| Page Object Model | Locators and actions live in page classes | A UI change is fixed in one place |
| Interface per page | Separate Android and iOS classes | Platform differences stay out of the steps |
| Thread safety | `ThreadLocal` driver and Appium service | Android and iOS can run side by side |
| Device profiles | One JSON file per device | Add a device without changing Java code |
| Parameterised suites | `profile` and `port` in TestNG XML | Choose devices at run time |
| Local or cloud switch | `remote.enable` flag | Same tests run in both places |
| Dependency injection | PicoContainer injects `ScenarioContext` | Steps share data without static variables |
| Secrets | Sauce credentials passed as `-D` properties | Keys need not be committed |

**Parallel execution:** `testng.xml` uses `parallel="tests"` with `thread-count="2"`. Each `<test>` block gets its own thread, port and driver. Both devices run the same scenarios. Scenarios on one device run one after another.

**Locators:** mostly accessibility IDs, which are shared by both platforms. Where needed, Android uses UiAutomator or XPath, and iOS uses predicate strings or class chains.

**Waits:** a 5-second implicit wait is set on the driver, and `BasePage` uses `FluentWait` (2 seconds, polling every second) for visibility checks.

---

## 6. Configuration

### `Config.properties`

| Property | Purpose |
|---|---|
| `apk.app.package`, `apk.app.activity`, `apk.app.file` | Android app details |
| `app.bundle.id`, `app.file` | iOS app details (`.app` for local, `.zip` for Sauce Labs) |
| `appium.js.path`, `appium.node.path`, `appium.server.address` | Local Appium server (machine-specific paths) |
| `test.data.file` | Excel file name |
| `remote.enable` | `true` for Sauce Labs, `false` for local |
| `remote.username`, `remote.accessKey`, `remote.url` | Sauce Labs connection. Leave credentials blank in Git |

### Device profile

```json
{
  "platform": { "name": "android", "version": "37.0" },
  "device": { "name": "Pixel_8", "type": "virtual" },
  "automation_name": "UiAutomator2",
  "no_reset": false
}
```

| Suite file | Profiles used | Intended target |
|---|---|---|
| `testng.xml` | `local.virtual.pixel8`, `local.virtual.iphone17` | Local |
| `testng-android.xml` | `remote.real.samsunggalaxys23` | Sauce Labs |
| `testng-ios.xml` | `remote.virtual.iphone17` | Sauce Labs |

The suite file and `remote.enable` must agree: use local suites with `false` and remote suites with `true`.

---

## 7. Running the tests

### Prerequisites

- JDK 17 and Maven
- **Sauce Labs runs:** an account, and both app files uploaded to Sauce storage with the names used in `Config.properties`
- **Local runs:** Node.js, Appium 2 or later with the `uiautomator2` and `xcuitest` drivers, Android SDK with the AVD, and macOS with Xcode for iOS

### On Sauce Labs

Set `remote.enable=true`, then:

```bash
mvn clean test -DsuiteXmlFile=testng-android.xml \
  -Dremote.username=<user> -Dremote.accessKey=<key> \
  "-Dcucumber.filter.tags=@sanity"
```

### Locally

Set `remote.enable=false`, set `app.file` to the `.app` name, update the Appium and Node paths, then:

```bash
mvn clean test -DsuiteXmlFile=testng.xml "-Dcucumber.filter.tags=@sanity"
```

See the local-run gap in section 11 first.

`-DsuiteXmlFile` is required. Without `-Dcucumber.filter.tags`, the runner's default tag `@Login001` applies.

---

## 8. Reporting

| Report | Location | Notes |
|---|---|---|
| Allure | `target/allure-results` | View with `allure serve target/allure-results` |
| Cucumber HTML | `reports/cucumber.html` | Basic summary |
| Sauce Labs | Sauce dashboard | Video and logs, marked passed or failed |

- Screenshots are attached at key steps and on failure. The AspectJ agent in `pom.xml` makes Allure's `@Attachment` annotation work.
- `DeviceAllureListener` adds the platform and device to each result name. Without it, Allure would treat the Android and iOS runs of one scenario as retries of the same test.

---

## 9. CI with Jenkins

```mermaid
flowchart LR
    T["Trigger<br/>weekdays about 22:00<br/>or manual"] --> A[Git Checkout]
    A --> B["Run Appium Tests<br/>mvn clean test"]
    B --> C[Allure Report]
    B -.test failure.-> U[Build marked UNSTABLE]
    U -.report still published.-> C
```

| Item | Value |
|---|---|
| Parameters | `BRANCH`, `TESTNG_SUITE`, `SCENARIO_TAG` |
| Schedule | `0 22 * * 1-5` |
| Credentials needed | `github-creds`, `sauce-username`, `sauce-access-key` |
| Tools and plugins | Maven installation named `MAVEN_3`, Allure plugin and command line |
| Agent | macOS or Linux, because the pipeline uses `sh` |

---

## 10. Adding a new test

1. Write the scenario in `src/test/resources/features` and tag it.
2. Add a data row in `TestData.xlsx` with a unique `TestCaseID`.
3. Add or extend a page interface in `pages/interfaces`.
4. Implement it in `pages/android` and `pages/ios`, extending `BasePage`.
5. Add step definitions in `glue` that call the interface.
6. Run it with `-Dcucumber.filter.tags=@YourTag`.

---

## 11. Current status and known gaps

**Implemented:** login with valid credentials (`@sanity`, `@regression`), end to end from feature file to page objects.

**In progress:** the checkout scenario (`@Checkout-001`). Its data-read, login and banner steps exist. The product, cart and checkout steps are not implemented, and `CartSteps`, `CheckoutInfoSteps` and `ProductCatalogueSteps` are empty.

**Improvements to make:**

| Gap | Suggested fix |
|---|---|
| The After hook sends a Sauce-only command even on local runs, which is likely to fail the hook and skip driver cleanup | Call it only when `remote.enable` is true |
| `appium:noReset` is read from `automation_name` instead of `no_reset` | Read the `no_reset` key |
| Jenkins defaults to `testng.xml` (local devices) while the config has `remote.enable=true` | Default to a remote suite |
| Jenkins uses `sh` only | Use `bat` on Windows agents |
| Multi-word tag expressions are unquoted in the Jenkinsfile | Quote the `-Dcucumber.filter.tags` argument |
| Implicit and explicit waits are mixed | Prefer explicit waits |
| Appium paths are machine-specific and committed | Allow overrides through system properties |
| Both parallel tests write the same Cucumber HTML file | Rely on Allure or give each run its own file |
| No `.gitignore` | Exclude `target/`, `reports/` and IDE files |

---

## 12. Explaining this project in an interview

### "Describe your current project structure" (about 30 seconds)

> "It's a cross-platform mobile automation framework for an e-commerce sample app, built in Java with Appium, Cucumber and TestNG, using Maven. It follows the Page Object Model with separate Android and iOS implementations behind common interfaces, so one set of feature files covers both platforms. It runs locally or on Sauce Labs, reports with Allure and is triggered through Jenkins."

### Detailed version (about 2 minutes)

> "The code is split into two parts. `src/main` has the core: a DriverManager that creates Android or iOS drivers, an AppiumServiceManager for the local server, a ReportsManager, and utilities for configuration, JSON device profiles, Excel data and gestures.
>
> `src/test` has the tests: feature files, step definitions, page objects, hooks and the TestNG runner.
>
> Execution starts with Maven picking a TestNG suite. The suite passes a device profile and port to the runner. A Cucumber Before hook creates the driver, the steps call page interfaces, and the After hook updates the result, takes a screenshot on failure and closes the session.
>
> Drivers are held in ThreadLocal, so Android and iOS run in parallel. Test data comes from Excel and is shared between steps through a ScenarioContext injected by PicoContainer. Jenkins runs it on a weekday schedule and publishes the Allure report. The login flow is implemented and checkout is still being built."

A simple way to remember the order: **Stack → Layers → Flow → Data → Parallel → Reports → CI**.

### Likely follow-up questions

**How do you support both Android and iOS?**
Common interfaces such as `ILoginPage`, with one class per platform. The step class checks the driver type and creates the matching page.

**How do you handle parallel execution?**
TestNG `parallel="tests"`, one `<test>` block per device with its own port, and `ThreadLocal` for the driver and Appium service.

**Where is the driver initialised and closed?**
In the Cucumber `@Before` and `@After` hooks in `BaseTest`, through `DriverManager`. Each scenario gets a fresh session.

**Why both TestNG and Cucumber?**
Cucumber gives readable scenarios and tag filtering. TestNG gives suite files, device parameters and parallel execution.

**How do you share data between step classes?**
PicoContainer injects one `ScenarioContext` per scenario into the step class constructors.

**How do you manage test data?**
Excel, one sheet per feature, queried with Fillo by test case ID.

**How do you run only selected tests?**
Cucumber tags, passed as `-Dcucumber.filter.tags`.

**How do you keep credentials safe?**
They are stored in Jenkins credentials and passed as system properties, which take priority over the properties file.

**Tell me about a tricky problem this framework handles.**
- Android and iOS results merged in Allure. A custom lifecycle listener gives each device its own history ID.
- iOS username entry is done one character at a time, and the login button is tapped by coordinates.

**What would you improve?**
Pick two or three items from section 11, such as guarding the Sauce status call, fixing `noReset` and tidying the waits.

> **Tip:** describe only the parts you can open in the code and explain, and be clear about which parts you built yourself.
