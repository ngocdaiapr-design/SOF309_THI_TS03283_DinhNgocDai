package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentTest;
import com.demo.selenium.utils.ExtentReportManager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

public abstract class BaseSeleniumTest {
    protected static final String BASE_URL = "http://localhost:8080";
    protected WebDriver driver;
    protected ExtentTest extentTest;

    @BeforeEach
    void initDriver(TestInfo testInfo) {
        ChromeOptions options = new ChromeOptions();
        if ("true".equalsIgnoreCase(System.getenv("HEADLESS"))
                || "true".equalsIgnoreCase(System.getProperty("headless"))) {
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        }
        options.addArguments("--window-size=1366,768");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        extentTest = ExtentReportManager.getInstance().createTest(testInfo.getDisplayName());
    }

    protected String takeScreenshot(String prefix) {
        try {
            File dir = new File("target/screenshots");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String filename = prefix + "_" + System.currentTimeMillis() + ".png";
            Path dest = Path.of("target/screenshots", filename);
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            return dest.toAbsolutePath().toString();
        } catch (IOException e) {
            return null;
        }
    }

    @AfterEach
    void tearDown(TestInfo testInfo) {
        String shotPath = takeScreenshot(testInfo.getDisplayName().replaceAll("[^a-zA-Z0-9_-]", "_"));
        if (shotPath != null && extentTest != null) {
            extentTest.addScreenCaptureFromPath(shotPath);
        }
        if (driver != null) {
            driver.quit();
        }
    }

    @AfterAll
    static void flushReport() {
        ExtentReportManager.getInstance().flush();
    }
}