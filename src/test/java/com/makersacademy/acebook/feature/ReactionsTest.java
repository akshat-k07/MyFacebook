package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.repository.UserRepository;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Duration;

public class ReactionsTest {
//    @Autowired
//    ReactionRepository reactionRepository;

    WebDriver driver;

    @Before
    public void setup() {
        System.setProperty("webdriver.chrome.driver", "/usr/local/bin/chromedriver");
        driver = new ChromeDriver();
    }

    @After
    public void tearDown() {
        driver.close();
    }

    public void loginAsUserTest() {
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
    public void likeCountChangesWhenUserLikesOrUnlikesPost() {
        loginAsUserTest();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement likeButton = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("like-btn-4"))
        );
        // Like Post
        likeButton.click();
        WebElement likeCount = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("like-count-4"))
        );
        String likeCountText = likeCount.getText();
        Assert.assertEquals("1", likeCountText);
        // Unlike Post
        likeButton.click();
        WebElement likeCountDiv = driver.findElement(By.id("like-count-div-4"));
        String likeCountClass = likeCountDiv.getAttribute("class");
        Assert.assertTrue(likeCountClass.contains("d-none"));
    }
    @Test
    public void userAddedToLikesListWhenUserLikesPost() {
        loginAsUserTest();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement likeButton = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("like-btn-4"))
        );
        likeButton.click();
        WebElement likeCount = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("like-count-4"))
        );
        likeCount.click();
        WebElement reactions = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("post-reactions-4"))
        );
        String reactionsText = reactions.getText();
        Assert.assertTrue(reactionsText.contains("Richard Watterson"));
//         Reset by unliking
        driver.get("http://localhost:8080/posts");
        likeButton = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("like-btn-4"))
        );
        likeButton.click();
    }
}