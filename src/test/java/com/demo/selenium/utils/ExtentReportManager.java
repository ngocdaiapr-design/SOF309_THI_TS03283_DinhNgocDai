package com.demo.selenium.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import java.io.File;

public class ExtentReportManager {
    private static ExtentReports extent;

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            File reportDir = new File("target/extent-reports");
            if (!reportDir.exists()) {
                reportDir.mkdirs();
            }
            ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-reports/selenium-report.html");
            spark.config().setReportName("Library Mini Selenium Report");
            spark.config().setDocumentTitle("SOF309 Selenium Test Report");

            extent = new ExtentReports();
            extent.attachReporter(spark);
        }
        return extent;
    }
}