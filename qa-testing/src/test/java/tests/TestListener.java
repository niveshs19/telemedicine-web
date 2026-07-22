package tests;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.io.FileHandler;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import utilities.ExcelReporter;
import utilities.HTMLReporter;
import utilities.ConfigReader;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class TestListener implements ITestListener {
    private ExtentTest test;
    private int passed = 0;
    private int failed = 0;
    private int skipped = 0;
    private StringBuilder failedTestsDetails = new StringBuilder();

    @Override
    public void onTestStart(ITestResult result) {
        test = HTMLReporter.createTest(result.getMethod().getMethodName());
        test.log(Status.INFO, "Started test execution for: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        passed++;
        long duration = result.getEndMillis() - result.getStartMillis();
        test.log(Status.PASS, "Test passed successfully.");
        ExcelReporter.recordResult(
            "TC-" + result.getMethod().getMethodName().hashCode(),
            result.getMethod().getMethodName(),
            "PASS",
            duration,
            null
        );
    }

    @Override
    public void onTestFailure(ITestResult result) {
        failed++;
        long duration = result.getEndMillis() - result.getStartMillis();
        String errorMessage = result.getThrowable().getMessage();
        test.log(Status.FAIL, "Test failed: " + errorMessage);
        
        failedTestsDetails.append("- ").append(result.getMethod().getMethodName())
                .append("\n  Reason: ").append(errorMessage).append("\n");

        // Retrieve WebDriver instance from BaseTest
        Object testInstance = result.getInstance();
        if (testInstance instanceof BaseTest) {
            WebDriver driver = ((BaseTest) testInstance).getDriver();
            if (driver != null) {
                String screenshotName = result.getMethod().getMethodName() + "_" + System.currentTimeMillis() + ".png";
                String screenshotDirPath = "Test Results/Screenshots/";
                String screenshotPath = screenshotDirPath + screenshotName;
                
                try {
                    Files.createDirectories(Paths.get(screenshotDirPath));
                    File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                    File destFile = new File(screenshotPath);
                    FileHandler.copy(srcFile, destFile);
                    test.addScreenCaptureFromPath("../Screenshots/" + screenshotName, "Failure Screenshot");
                    test.log(Status.INFO, "Failure screenshot saved at: " + screenshotPath);
                } catch (IOException e) {
                    test.log(Status.WARNING, "Failed to capture screenshot: " + e.getMessage());
                }
            }
        }

        ExcelReporter.recordResult(
            "TC-" + result.getMethod().getMethodName().hashCode(),
            result.getMethod().getMethodName(),
            "FAIL",
            duration,
            errorMessage
        );
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        skipped++;
        long duration = result.getEndMillis() - result.getStartMillis();
        test.log(Status.SKIP, "Test skipped.");
        ExcelReporter.recordResult(
            "TC-" + result.getMethod().getMethodName().hashCode(),
            result.getMethod().getMethodName(),
            "SKIP",
            duration,
            "Test was skipped."
        );
    }

    @Override
    public void onFinish(ITestContext context) {
        // Flush HTML Report
        HTMLReporter.flush();

        // Generate Excel Report
        ExcelReporter.generateReport();

        // Generate Markdown Summary
        generateMarkdownSummary();
    }

    private void generateMarkdownSummary() {
        int total = passed + failed + skipped;
        double passRate = total > 0 ? ((double) passed / total) * 100 : 0;
        String baseUrl = ConfigReader.getProperty("baseUrl");

        String summaryContent = "# Live GitHub Pages E2E Test Summary\n\n" +
                "Deployment URL:\n" +
                baseUrl + "\n\n" +
                "Total Tests: " + total + "\n" +
                "Passed: " + passed + "\n" +
                "Failed: " + failed + "\n" +
                "Skipped: " + skipped + "\n" +
                "Pass Percentage: " + String.format("%.2f", passRate) + "%\n\n";

        if (failed > 0) {
            summaryContent += "Failed Tests:\n" + failedTestsDetails.toString();
        } else {
            summaryContent += "Failed Tests: None\n";
        }

        String summaryDir = "Test Results/Summary/";
        String summaryPath = summaryDir + "summary.md";
        try {
            Files.createDirectories(Paths.get(summaryDir));
            try (FileWriter writer = new FileWriter(summaryPath)) {
                writer.write(summaryContent);
            }
            System.out.println("Execution Summary report generated at: " + summaryPath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
