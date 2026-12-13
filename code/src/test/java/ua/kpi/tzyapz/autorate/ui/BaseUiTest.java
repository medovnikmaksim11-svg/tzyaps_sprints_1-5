package ua.kpi.tzyapz.autorate.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Спільний життєвий цикл UI-тестів: кожен тест відкриває власний браузер і закриває його.
 * Параметри (необов'язкові): -Dautorate.url, -Dautorate.login, -Dautorate.password,
 * -Dheaded=true — показати вікно браузера (для демо).
 */
@Tag("ui")
abstract class BaseUiTest {

    static final String BASE_URL = System.getProperty("autorate.url", "https://buggy.justtestit.org");
    static final String LOGIN = System.getProperty("autorate.login", "mma-main");
    static final String PASSWORD = System.getProperty("autorate.password", "zV3ALTgI_");

    static final By LOGIN_FIELD = By.name("login");
    static final By PASSWORD_FIELD = By.name("password");
    static final By LOGIN_BUTTON = By.xpath("//button[normalize-space()='Login']");
    static final By LOGOUT_LINK = By.linkText("Logout");
    static final By PROFILE_LINK = By.linkText("Profile");

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeEach
    void openBrowser() {
        ChromeOptions options = new ChromeOptions();
        if (!Boolean.getBoolean("headed")) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1366,900", "--incognito");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** Відкриває сторінку demo і чекає, поки з'явиться поле логіна у верхній панелі. */
    protected void openPage(String path) {
        driver.get(BASE_URL + path);
        wait.until(ExpectedConditions.visibilityOfElementLocated(LOGIN_FIELD));
    }

    /** Вводить логін і пароль у верхній панелі та натискає «Login». */
    protected void submitLogin(String login, String password) {
        WebElement loginField = wait.until(ExpectedConditions.visibilityOfElementLocated(LOGIN_FIELD));
        loginField.clear();
        loginField.sendKeys(login);
        WebElement passwordField = driver.findElement(PASSWORD_FIELD);
        passwordField.clear();
        passwordField.sendKeys(password);
        driver.findElement(LOGIN_BUTTON).click();
    }
}
