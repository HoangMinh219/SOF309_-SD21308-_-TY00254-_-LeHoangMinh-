package com.polycoffee.ui.listeners;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.polycoffee.ui.support.DriverFactory;

/**
 * TestNG ITestListener: tự động chụp ảnh màn hình lưu vào thư mục screenshots/ khi có kịch bản UI FAIL.
 */
public class ScreenshotListener implements ITestListener {
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");
    private static final Path SCREENSHOT_DIR = Paths.get("screenshots");

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.printf("[PASS] %s.%s%n",
                result.getTestClass().getRealClass().getSimpleName(),
                result.getMethod().getMethodName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.printf("[SKIP] %s.%s%n",
                result.getTestClass().getRealClass().getSimpleName(),
                result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String className = result.getTestClass().getRealClass().getSimpleName();
        String methodName = result.getMethod().getMethodName();
        System.out.printf("[FAIL] %s.%s%n", className, methodName);

        WebDriver driver = DriverFactory.getDriver();
        if (!(driver instanceof TakesScreenshot screenshotDriver)) {
            return;
        }
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            String filename = className + "_" + methodName + "_" + LocalDateTime.now().format(TS_FMT) + ".png";
            Path target = SCREENSHOT_DIR.resolve(filename);
            byte[] png = screenshotDriver.getScreenshotAs(OutputType.BYTES);
            Files.write(target, png);
            System.out.println("  -> Đã lưu ảnh lỗi tại: " + target.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("  -> Không thể lưu ảnh lỗi: " + e.getMessage());
        }
    }
}
