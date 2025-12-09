package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.UserRepository;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest
//@ActiveProfiles("test")
public class UserStatusTest {

    @Autowired
    UserRepository userRepository;

    WebDriver driver;

    @Before
    public void setup() {
        System.setProperty("webdriver.chrome.driver", "/usr/local/bin/chromedriver");
        driver = new ChromeDriver();
    }

    @After
    public void tearDown() {
        driver.quit();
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

    public void loginAsBannedUser() {
        // Login as Air Bender
        // This will only work if a user with an email of stuff@stuff.com
        // is both in the database and Auth0 user.
        //---
        //Log in.
        String email = "stuff@stuff.com";
        driver.get("http://localhost:8080/");
        driver.findElement(By.name("username")).sendKeys(email);
        driver.findElement(By.name("password")).sendKeys("Password!23");
        driver.findElement(By.name("action")).click();
        driver.get("http://localhost:8080/");
    }

    @Test
    public void loggedInUserHasStatusOfOnline() {
        loginAsUserTest();
        driver.get("http://localhost:8080/users/1");
        String status = driver.findElement(By.className("seltest_status")).getText();
        Assert.assertEquals("Status: ONLINE", status);
    }

    @Test
    public void nonLoggedInUserHasStatusOfOffline() {
        loginAsUserTest();
        driver.get("http://localhost:8080/users/2");
        String status = driver.findElement(By.className("seltest_status")).getText();
        Assert.assertEquals("Status: OFFLINE", status);
    }


    @Test
    public void BannedUserShouldBeRedirectedToBannedPage() {
        loginAsBannedUser();
        String URL = driver.getCurrentUrl();
        Assert.assertEquals("http://localhost:8080/users/banned", URL);
    }

    @Test
    public void BannedUserShouldNotBeAbleToLeaveBannedPageBannedPage() {
        loginAsBannedUser();
        driver.get("http://localhost:8080/users");
        String URL = driver.getCurrentUrl();
        Assert.assertEquals("http://localhost:8080/users/banned", URL);
    }

}
