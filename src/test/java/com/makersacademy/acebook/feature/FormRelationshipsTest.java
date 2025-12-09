package com.makersacademy.acebook.feature;

import com.github.javafaker.Faker;
import com.makersacademy.acebook.model.Relationship;
import com.makersacademy.acebook.repository.RelationshipRepository;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

public class FormRelationshipsTest {
    @Autowired
    private RelationshipRepository relationshipRepository;

    WebDriver driver;
    Faker faker;

    @Before
    public void setup() {
        System.setProperty("webdriver.chrome.driver", "/usr/local/bin/chromedriver");
        driver = new ChromeDriver();
        loginAsExistingUser();
    }

    @After
    public void tearDown() {
        driver.close();
    }

    public void resetFriendship() {
        Optional<Relationship> optTestRelationship = relationshipRepository.findBySenderIdAndReceiverId(1L, 4L);
        optTestRelationship.ifPresent(testRelationship -> relationshipRepository.delete(testRelationship));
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
    public void addedFriendAppearsAsPending() {
        driver.get("http://localhost:8080/users/4");
        By addButton = By.id("add-btn");
        driver.findElement(addButton).click();
        String relationshipStatus = driver.findElement(By.id("pending-btn")).getText();
        Assert.assertEquals("Friendship Pending", relationshipStatus);
        resetFriendship();
    }
}
