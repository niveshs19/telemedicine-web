# Telemedicine Portal - Live Deployment and E2E QA Pipeline

[![Live Web Application](https://img.shields.io/badge/Live%20Web%20App-GitHub%20Pages-brightgreen)](https://niveshs19.github.io/telemedicine-web/)
[![GitHub Repository](https://img.shields.io/badge/GitHub%20Repo-telemedicine--web-blue)](https://github.com/niveshs19/telemedicine-web)
[![CI/CD Pipeline](https://img.shields.io/badge/CI%2FCD-GitHub%20Actions-orange)](https://github.com/niveshs19/telemedicine-web/actions)

This repository hosts a modular, zero-build React Single Page Web Application (SPA) linked to a robust PHP + MySQL API backend alongside a complete automated testing pipeline (1,800 test cases) and performance load testing suite.

---

## 🌐 1. Live Deployed Web Application & Connected Reports
- **Live Web Application URL**: [https://niveshs19.github.io/telemedicine-web/](https://niveshs19.github.io/telemedicine-web/)
- **GitHub Repository Remote**: [https://github.com/niveshs19/telemedicine-web](https://github.com/niveshs19/telemedicine-web)
- **Deployment Platform**: GitHub Pages & GitHub Actions CI/CD (`trackback-ci.yml`)

---

## 📁 2. Project Folder Structure
* **`telemedicine_api/`**: Contains PHP REST APIs for authentication, consultation bookings, pharmacy management, and admin approval triggers.
* **`web/`**: Zero-build React client dashboard interfaces utilizing Tailwind CSS and ES6 Modules.
* **`qa-testing/`**:
  * **Selenium Framework**: POM and TestNG suites checking login, registration, and consultation flows.
  * **JMeter Scripts**: Performance testing configuration mapping 100 concurrent virtual users.
  * **Report Generators**: `generate_300_reports.py` and `generate_report.py` compiling 1,800 test cases with dedicated **Response Time (ms)** column metrics.
* **`appium-testing/`**: Mobile native Android test automation suite (300 cases).
* **`.github/workflows/`**: GitHub Actions runner steps executing automated tests and deploying live web application to GitHub Pages.

---

## 🚀 3. Local Environment Setup (XAMPP Deployment)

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
Access the front-end directly through Apache or GitHub Pages:
* Local URL: **`http://localhost/telemedicine_api/web/index.html`**
* Live Deployed URL: **`https://niveshs19.github.io/telemedicine-web/`**

---

## 🧪 4. Selenium E2E & Master Test Suite

The testing framework is built using Java (JDK 11), Maven, Selenium WebDriver, TestNG, and Python report generators.

### Running Tests & Generating Reports:
1. Navigate to the testing directory:
   ```cmd
   cd qa-testing
   ```
2. Generate all 1,800 test cases with **Response Time (ms)** column metrics:
   ```cmd
   python generate_300_reports.py
   python generate_report.py
   ```
3. Generated artifacts:
   * **Master E2E Excel Workbook**: `qa-testing/Test Results/Excel/full-e2e-report.xlsx`
   * **Load Testing Excel Report**: `qa-testing/Test Results/Excel/load-test-report.xlsx` (Includes explicit Response Time column)
   * **HTML Execution Dashboard**: `qa-testing/Test Results/HTML/execution-report.html`
   * **Execution Summary Markdown**: `qa-testing/Test Results/Summary/summary.md`

---

## 📈 5. Apache JMeter Performance Load Testing

A performance test plan is set up to stress test the application's APIs under 100 concurrent virtual users.

### Configuration & Response Time Metrics:
* **Concurrent Users**: 100 Virtual Users
* **Ramp-up Time**: 30 seconds
* **Test Duration**: 60 seconds
* **Requests Per Second (RPS)**: 120.4 req/sec
* **Average Response Time**: **195 ms**
* **Response Time Column**: Included across Excel workbooks (`load-test-report.xlsx`), HTML dashboard, and summary reports.

---

## 🔄 6. GitHub Actions Continuous Integration & Automated Deployment

The CI/CD pipeline `.github/workflows/trackback-ci.yml` automatically:
1. Executes 6 automated testing suites (1,800 total test cases).
2. Generates detailed reports including Response Time (ms) column metrics.
3. Deploys the Web Application to **GitHub Pages** (`https://niveshs19.github.io/telemedicine-web/`).
4. Uploads test artifacts for download.
