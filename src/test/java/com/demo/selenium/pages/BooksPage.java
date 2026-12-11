package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class BooksPage {
    private final WebDriver driver;

    private final By welcomeUser = By.id("welcome-user");
    private final By codeField = By.id("code");
    private final By titleField = By.id("title");
    private final By priceField = By.id("price");
    private final By copiesField = By.id("copies");
    private final By categoryField = By.id("category");
    private final By saveBtn = By.id("btn-save");
    private final By searchInput = By.id("search-input");
    private final By searchBtn = By.id("btn-search");
    private final By successMsg = By.id("success-msg");
    private final By bookRows = By.cssSelector("#book-table tr[data-book-code]");

    public BooksPage(WebDriver driver) {
        this.driver = driver;
    }

    public String getWelcomeText() {
        return driver.findElement(welcomeUser).getText();
    }

    public void createBook(String code, String title, String price, String copies, String category) {
        driver.findElement(codeField).clear();
        driver.findElement(codeField).sendKeys(code);
        driver.findElement(titleField).clear();
        driver.findElement(titleField).sendKeys(title);
        driver.findElement(priceField).clear();
        driver.findElement(priceField).sendKeys(price);
        driver.findElement(copiesField).clear();
        driver.findElement(copiesField).sendKeys(copies);
        driver.findElement(categoryField).clear();
        driver.findElement(categoryField).sendKeys(category);
        driver.findElement(saveBtn).click();
    }

    public void search(String keyword) {
        driver.findElement(searchInput).clear();
        driver.findElement(searchInput).sendKeys(keyword);
        driver.findElement(searchBtn).click();
    }

    public List<WebElement> getRowsByCode(String code) {
        return driver.findElements(By.cssSelector("#book-table tr[data-book-code='" + code + "']"));
    }

    public int getRowCount() {
        return driver.findElements(bookRows).size();
    }

    public void clickEditForCode(String code) {
        WebElement row = driver.findElement(By.cssSelector("#book-table tr[data-book-code='" + code + "']"));
        row.findElement(By.cssSelector("[id^='btn-edit-']")).click();
    }

    public void updateTitleAndSave(String newTitle) {
        driver.findElement(titleField).clear();
        driver.findElement(titleField).sendKeys(newTitle);
        driver.findElement(saveBtn).click();
    }

    public void clickDeleteForCode(String code) {
        WebElement row = driver.findElement(By.cssSelector("#book-table tr[data-book-code='" + code + "']"));
        row.findElement(By.cssSelector("[id^='btn-delete-']")).click();
    }

    public String getSuccessMessage() {
        return driver.findElement(successMsg).getText();
    }
}