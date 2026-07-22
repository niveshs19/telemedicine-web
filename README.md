# Telemedicine Portal - Deployment and QA Pipeline

This repository hosts a modular, zero-build React Single Page Web Application (SPA) linked to a robust PHP + MySQL API backend alongside a complete automated testing pipeline.

---

## 1. Project Folder Structure
* **`telemedicine_api/`**: Contains the PHP REST APIs for authentications, consultation bookings, pharmacy management, and administrator approval triggers.
* **`web/`**: Zero-build React client dashboard interfaces utilizing Tailwind CSS and ES6 Modules.
* **`qa-testing/`**:
  * **Selenium Framework**: POM and TestNG suites checking login, registration, and consultation flows.
  * **JMeter Scripts**: Performance testing configuration mapping 100 concurrent virtual users.
* **`.github/workflows/`**: GitHub Actions runner steps running headless automation tests on git push triggers.

---

## 2. Local Environment Setup (XAMPP Deployment)

### Step 1: Copy Assets to `htdocs`
Copy the `telemedicine_api` folder directly into your XAMPP installation directory:
```
C:\xampp\htdocs\telemedicine_api\
```

### Step 2: Database Setup
1. Start XAMPP Control Panel.
2. Click **Start** for **Apache** and **MySQL**.
3. Open your browser and navigate to `http://localhost/phpmyadmin/`.
4. Create a new database named **`telemedicine_db`**.
5. Import the SQL file located at:
   👉 `C:\xampp\htdocs\telemedicine_api\config\telemedicine_db.sql`

### Step 3: Run the Web Portal
Access the front-end directly through Apache:
* URL: **`http://localhost/telemedicine_api/web/index.html`**

---

## 3. Selenium E2E Automation Testing

The testing framework is built using **Java (JDK 11)**, **Maven**, **Selenium WebDriver**, and **TestNG**.

### Preconditions:
1. Ensure Java JDK 11 and Maven are installed.
2. Install Google Chrome.

### Running Tests Locally:
1. Navigate to the testing directory:
   ```cmd
   cd C:\Users\lenovo\AndroidStudioProjects\TELEMEDICINE4\qa-testing
   ```
2. Run the test suite:
   ```cmd
   mvn clean test -Dheadless=false
   ```
3. After execution, the following test reports will be generated:
   * **HTML Execution Report**: `qa-testing/Test Results/HTML/execution-report.html`
   * **Excel Automation Report**: `qa-testing/Test Results/Excel/Automation_Test_Report.xlsx`
   * **Execution Summary**: `qa-testing/Test Results/Summary/summary.md`
   * **Screenshots on Failure**: `qa-testing/Test Results/Screenshots/`

---

## 4. Apache JMeter Performance Load Testing

A performance test plan is set up to stress the application's APIs.

### Configuration Metrics:
* **Concurrent Users**: 100
* **Ramp-up Time**: 30 seconds
* **Test Duration**: 60 seconds
* **Target Scenarios**: Login POST, Pending Requests GET.

### Running Load Tests:
1. Download and open **Apache JMeter**.
2. Click **File -> Open** and load the test file:
   👉 `qa-testing/jmeter/Telemedicine_Load_Test.jmx`
3. Click the **Start (Play)** button to execute. Results will be logged inside the CSV Listener or custom HTML Dashboards.

---

## 5. GitHub Actions Continuous Integration (CI)

A workflow file is configured to run tests automatically on every repository push or pull request:
* Configuration File: `.github/workflows/functional-tests.yml`
* **Workflow Tasks**:
  1. Spins up Ubuntu server.
  2. Sets up JDK 11 environment.
  3. Launches local PHP server in background hosting portals.
  4. Runs Selenium tests in headless Chrome mode.
  5. Captures screenshots and saves execution logs.
  6. Compiles reports and uploads output folder as build artifacts.
  7. Publishes test metrics summary directly to the GitHub Step log.
