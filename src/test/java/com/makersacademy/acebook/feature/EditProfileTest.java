package com.makersacademy.acebook.feature;

import org.junit.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class EditProfileTest {

    WebDriver driver;

    @Before
    public void setup() {
        System.setProperty("webdriver.chrome.driver", "/usr/local/bin/chromedriver");
        driver = new ChromeDriver();
        loginAsExistingUser();
    }

    @After
    public void tearDown() {
        driver.quit();
    }

    public void loginAsExistingUser() {
        // Login as Richard Watterson
        // This will only work if a user with an email of test@testing.com
        // is both in the database and Auth0 user.
        //---
        //Log in.
        String email = "test@testing.com";
        driver.get("http://localhost:8080/");
        driver.findElement(By.name("username")).sendKeys(email);
        driver.findElement(By.name("password")).sendKeys("Password!23");
        driver.findElement(By.name("action")).click();
        driver.get("http://localhost:8080/");
    }


    @Test
    public void userCanEditTheirOwnProfileName() {
        // Assuming test@testing.com is user 1
        driver.get("http://localhost:8080/users/1");
        driver.findElement(By.className("button")).click();
        driver.findElement(By.name("full_name")).clear();
        driver.findElement(By.name("full_name")).sendKeys("Rich Watterson");
        WebElement oldPage = driver.findElement(By.tagName("html"));
        driver.findElement(By.id("submit")).click();
        // Wait for page to reload after submit (up to a max of 5 seconds)
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.stalenessOf(oldPage));
        String h1 = driver.findElement(By.cssSelector("h1")).getText();
        Assert.assertEquals("Rich Watterson", h1);
    }

    // This currently won't work as it updates the email in the database but
    // not in auth0 so when it compares loggedInUser to currentUser
    // The loggedInUser email has not been updated (auth0)
    @Ignore
    @Test
    public void userCanEditTheirOwnProfileEmail() {
        // Assuming test@testing.com is user 1
        driver.get("http://localhost:8080/users/1");
        driver.findElement(By.className("button")).click();
        driver.findElement(By.name("email")).clear();
        driver.findElement(By.name("email")).sendKeys("anotheremail@makers.tech");
        WebElement oldPage = driver.findElement(By.tagName("html"));
        driver.findElement(By.id("submit")).click();
        // Wait for page to reload after submit (up to a max of 5 seconds)
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.stalenessOf(oldPage));
        String emailText = driver.findElement(By.className("seltest_email")).getText();
        Assert.assertEquals("anotheremail@makers.tech", emailText);
    }

    @Test
    public void userCanEditTheirOwnProfileBio() {
        // Assuming test@testing.com is user 1
        driver.get("http://localhost:8080/users/1");
        driver.findElement(By.className("button")).click();
        driver.findElement(By.name("bio")).clear();
        driver.findElement(By.name("bio")).sendKeys("Rock climbing, Chess, Computational geophysics");
        WebElement oldPage = driver.findElement(By.tagName("html"));
        driver.findElement(By.id("submit")).click();
        // Wait for page to reload after submit (up to a max of 5 seconds)
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.stalenessOf(oldPage));
        String bioText = driver.findElement(By.className("seltest_bio")).getText();
        Assert.assertEquals("Rock climbing, Chess, Computational geophysics", bioText);
    }

    @Test
    public void userCanEditTheirOwnProfilePicture() {
        // Assuming test@testing.com is user 1
        driver.get("http://localhost:8080/users/1");
        driver.findElement(By.className("button")).click();
        driver.findElement(By.name("avatar")).clear();
        driver.findElement(By.name("avatar")).sendKeys("https://files.catbox.moe/mr6yy8.jpg");
        WebElement oldPage = driver.findElement(By.tagName("html"));
        driver.findElement(By.id("submit")).click();
        // Wait for page to reload after submit (up to a max of 5 seconds)
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.stalenessOf(oldPage));
        driver.findElement(By.className("button")).click();
        String imageURL = driver.findElement(By.name("avatar")).getAttribute("value");
        Assert.assertEquals("https://files.catbox.moe/mr6yy8.jpg", imageURL);
        // Reset avatar back to original
        driver.findElement(By.name("avatar")).clear();
        driver.findElement(By.name("avatar")).sendKeys("https://files.catbox.moe/hq3ys9.jpeg");
        driver.findElement(By.id("submit")).click();

        driver.findElement(By.className("button")).click();
        String resetUrl = driver.findElement(By.name("avatar")).getAttribute("value");
        Assert.assertEquals("https://files.catbox.moe/hq3ys9.jpeg", resetUrl);
    }

}
