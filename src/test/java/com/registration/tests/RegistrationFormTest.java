package com.registration.tests;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.ITestResult;

public class RegistrationFormTest {
    private WebDriver driver;
    private WebDriverWait wait;
    private String fileUrl;
    private Path artifactsDir;
    private Path logsDir;

    @BeforeMethod
    public void setup() {
        driver = new SafariDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        Path baseDir = Path.of(System.getProperty("user.dir"));
        fileUrl = "file://" + baseDir.resolve("index.html").toString();
        artifactsDir = baseDir.resolve("artifacts");
        logsDir = artifactsDir.resolve("logs");
        artifactsDir.toFile().mkdirs();
        logsDir.toFile().mkdirs();
    }

    @AfterMethod
    public void teardown(ITestResult result) {
        saveScreenshot("run-" + result.getName() + ".png");
        writeLog(result);
        if (driver != null) {
            driver.quit();
        }
    }

    private void fillRequired(boolean includeLastName) {
        WebElement firstName = driver.findElement(By.id("firstName"));
        firstName.clear();
        firstName.sendKeys("Jane");
        if (includeLastName) {
            WebElement lastName = driver.findElement(By.id("lastName"));
            lastName.clear();
            lastName.sendKeys("Doe");
        }
        WebElement email = driver.findElement(By.id("email"));
        email.clear();
        email.sendKeys("jane.doe@example.com");

        WebElement phone = driver.findElement(By.id("phone"));
        phone.clear();
        phone.sendKeys("+1 555 123 4567");

        WebElement gender = driver.findElement(By.cssSelector("input[name='gender'][value='Female']"));
        if (!gender.isSelected()) {
            gender.click();
        }

        WebElement password = driver.findElement(By.id("password"));
        password.clear();
        password.sendKeys("Str0ng!Pass");

        WebElement confirm = driver.findElement(By.id("confirmPassword"));
        confirm.clear();
        confirm.sendKeys("Str0ng!Pass");

        WebElement terms = driver.findElement(By.id("terms"));
        if (!terms.isSelected()) {
            terms.click();
        }
    }

    private void selectAndTriggerChange(By selectLocator, String visibleText) {
        WebElement selectEl = driver.findElement(selectLocator);
        new Select(selectEl).selectByVisibleText(visibleText);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));", selectEl);
    }

    private void saveScreenshot(String name) {
        File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        src.renameTo(artifactsDir.resolve(name).toFile());
    }

    private void writeLog(ITestResult result) {
        String status;
        if (result.getStatus() == ITestResult.SUCCESS) {
            status = "PASS";
        } else if (result.getStatus() == ITestResult.FAILURE) {
            status = "FAIL";
        } else {
            status = "SKIP";
        }

        Path logFile = logsDir.resolve("run-" + result.getName() + ".log");
        try (FileWriter writer = new FileWriter(logFile.toFile(), false)) {
            writer.write("Test: " + result.getName() + System.lineSeparator());
            writer.write("Status: " + status + System.lineSeparator());
            writer.write("Start: " + result.getStartMillis() + System.lineSeparator());
            writer.write("End: " + result.getEndMillis() + System.lineSeparator());
            if (result.getThrowable() != null) {
                writer.write("Error: " + result.getThrowable().toString() + System.lineSeparator());
            }
        } catch (IOException e) {
            System.err.println("Failed to write log file: " + e.getMessage());
        }
    }

    @Test
    public void automationFlowA_negativeScenario() {
        driver.get(fileUrl);
        System.out.println("Page URL: " + driver.getCurrentUrl());
        System.out.println("Page Title: " + driver.getTitle());

        fillRequired(false);
        selectAndTriggerChange(By.id("country"), "United States");

        driver.findElement(By.id("submitBtn")).click();

        WebElement lastNameError = driver.findElement(By.cssSelector(".error[data-for='lastName']"));
        Assert.assertTrue(lastNameError.getText().contains("Last name is required"));

        WebElement lastNameField = driver.findElement(By.id("lastName")).findElement(By.xpath(".."));
        Assert.assertTrue(lastNameField.getAttribute("class").contains("invalid"));

        saveScreenshot("error-state.png");
    }

    @Test
    public void automationFlowB_positiveScenario() {
        driver.get(fileUrl);

        selectAndTriggerChange(By.id("country"), "United States");
        wait.until(driver -> driver.findElement(By.id("state")).isEnabled());
        selectAndTriggerChange(By.id("state"), "California");
        wait.until(driver -> driver.findElement(By.id("city")).isEnabled());
        new Select(driver.findElement(By.id("city"))).selectByVisibleText("San Francisco");
        fillRequired(true);

        driver.findElement(By.id("submitBtn")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#formAlert.success")));
        String successText = driver.findElement(By.id("formAlert")).getText();
        Assert.assertTrue(successText.contains("Registration Successful"));

        Assert.assertEquals(driver.findElement(By.id("firstName")).getAttribute("value"), "");
        Assert.assertEquals(driver.findElement(By.id("lastName")).getAttribute("value"), "");

        saveScreenshot("success-state.png");
    }

    @Test
    public void automationFlowC_formLogicValidation() throws InterruptedException {
        driver.get(fileUrl);

        WebElement submit = driver.findElement(By.id("submitBtn"));
        Assert.assertTrue(submit.getAttribute("disabled") != null);

        selectAndTriggerChange(By.id("country"), "India");
        wait.until(driver -> driver.findElement(By.id("state")).isEnabled());
        WebElement stateSelect = driver.findElement(By.id("state"));
        Assert.assertTrue(stateSelect.getAttribute("disabled") == null);

        new Select(stateSelect).selectByVisibleText("Maharashtra");
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));", stateSelect);
        wait.until(driver -> driver.findElement(By.id("city")).isEnabled());
        WebElement citySelect = driver.findElement(By.id("city"));
        Assert.assertTrue(citySelect.getAttribute("disabled") == null);

        WebElement password = driver.findElement(By.id("password"));
        WebElement strengthLabel = driver.findElement(By.id("strengthLabel"));

        password.sendKeys("weak");
        Thread.sleep(200);
        Assert.assertEquals(strengthLabel.getText(), "Weak");

        password.clear();
        password.sendKeys("medium12");
        Thread.sleep(200);
        Assert.assertEquals(strengthLabel.getText(), "Medium");

        password.clear();
        password.sendKeys("Str0ng!Pass");
        Thread.sleep(200);
        Assert.assertEquals(strengthLabel.getText(), "Strong");

        WebElement confirm = driver.findElement(By.id("confirmPassword"));
        confirm.sendKeys("Mismatch");
        WebElement confirmError = driver.findElement(By.cssSelector(".error[data-for='confirmPassword']"));
        Assert.assertTrue(confirmError.getText().contains("Passwords do not match"));

        selectAndTriggerChange(By.id("country"), "United States");
        wait.until(driver -> driver.findElement(By.id("state")).isEnabled());
        selectAndTriggerChange(By.id("state"), "California");
        wait.until(driver -> driver.findElement(By.id("city")).isEnabled());
        new Select(driver.findElement(By.id("city"))).selectByVisibleText("San Francisco");
        fillRequired(true);
        confirm.clear();
        confirm.sendKeys("Str0ng!Pass");

        wait.until(driver -> driver.findElement(By.id("submitBtn")).getAttribute("disabled") == null);
        Assert.assertTrue(driver.findElement(By.id("submitBtn")).getAttribute("disabled") == null);
    }
}
