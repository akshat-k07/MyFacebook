package com.makersacademy.acebook.feature;

import com.github.javafaker.Faker;
import org.apache.commons.lang3.builder.ToStringSummary;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class FormRelationshipsTest {
    WebDriver driver;
    Faker faker;

    @Before
    public void setup() {
        System.setProperty("webdriver.chrome.driver", "/usr/local/bin/chromedriver");
        driver = new ChromeDriver();
    }

    @After
    public void tearDown() {
        driver.close();
    }

    public void login(String email, String password) {
        driver.get("http://localhost:8080/");
        driver.findElement(By.name("username")).sendKeys(email);
        driver.findElement(By.name("password")).sendKeys(password);
        driver.findElement(By.name("action")).click();
        driver.get("http://localhost:8080/");
    }

    @Test
    public void addedFriendAppearsAsPending() {
        login("test@testing.com", "Password!23");
        driver.get("http://localhost:8080/users/1");
        driver.findElement(By.id("add-friend-btn")).click();
        String relationshipStatus = driver.findElement(By.id("pending-btn")).getText();
        Assert.assertEquals("Friendship Pending", relationshipStatus);
    }

//    @Test
//    public void acceptedFriendAppearsAsFriend() {
//        login();
//        driver.get("http://localhost:8080/friends");
//        driver.findElement(By.id("accept-3")).click();
//        driver.get("http://localhost:8080/users/3");
//        String relationshipStatus = driver.findElement(By.id("pending-btn")).getText();
//    }

}
