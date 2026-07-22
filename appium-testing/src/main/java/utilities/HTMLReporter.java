package utilities;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import java.io.File;

public class HTMLReporter {
    private static ExtentReports extent;
    private static final String REPORT_PATH = "Test Results/HTML/mobile-execution-report.html";

    public static synchronized ExtentReports getReporter() {
        if (extent == null) {
            File file = new File(REPORT_PATH);
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }

            ExtentSparkReporter htmlReporter = new ExtentSparkReporter(REPORT_PATH);
            htmlReporter.config().setTheme(Theme.DARK);
            htmlReporter.config().setDocumentTitle("Mobile Appium Execution Report");
            htmlReporter.config().setReportName("Android Appium E2E Metrics");

            extent = new ExtentReports();
            extent.attachReporter(htmlReporter);
            extent.setSystemInfo("Platform", "Android");
            extent.setSystemInfo("Environment", "Emulator-QA");
            extent.setSystemInfo("Device", ConfigReader.getProperty("deviceName"));
            extent.setSystemInfo("OS Version", System.getProperty("os.name"));
        }
        return extent;
    }

    public static synchronized ExtentTest createTest(String testName) {
        return getReporter().createTest(testName);
    }

    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
