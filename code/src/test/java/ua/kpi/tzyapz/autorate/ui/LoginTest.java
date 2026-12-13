package ua.kpi.tzyapz.autorate.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.*;

/** WebDriver-тести входу і виходу за тест-кейсами спринта 3 (F-40, F-50, GUI-30). */
@DisplayName("UI: вхід і вихід з верхньої панелі")
class LoginTest extends BaseUiTest {

    private static final By INVALID_LOGIN_MESSAGE =
            By.xpath("//*[normalize-space()='Invalid username/password']");

    @Test
    @DisplayName("TC-010 (F-40): успішний вхід на сторінці марки, потім вихід")
    void successfulLoginOnMakePage() {
        openPage("/");
        // дані головної довантажуються асинхронно — чекаємо, поки посилання на марку стане клікабельним
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a[href*='/make/']"))).click();
        wait.until(ExpectedConditions.urlContains("/make/"));

        submitLogin(LOGIN, PASSWORD);
        wait.until(ExpectedConditions.visibilityOfElementLocated(LOGOUT_LINK));

        assertAll("верхня панель після входу",
                () -> assertTrue(driver.getCurrentUrl().contains("/make/"), "Користувач має лишитися на сторінці марки"),
                () -> assertTrue(driver.findElement(PROFILE_LINK).isDisplayed(), "Посилання «Profile»"),
                () -> assertTrue(driver.findElements(LOGIN_FIELD).isEmpty()
                        || !driver.findElement(LOGIN_FIELD).isDisplayed(), "Поле логіна приховано"));

        driver.findElement(LOGOUT_LINK).click();
        WebElement loginField = wait.until(ExpectedConditions.visibilityOfElementLocated(LOGIN_FIELD));
        assertTrue(loginField.isDisplayed(), "Після виходу панель має повернутися до вигляду для відвідувача");
    }

    @Test
    @DisplayName("TC-011 (F-40, GUI-30): невірний пароль — повідомлення, яке зникає після успішного входу")
    void wrongPasswordShowsMessage() {
        openPage("/");

        submitLogin(LOGIN, "Wrong-pass1");
        WebElement message = wait.until(ExpectedConditions.visibilityOfElementLocated(INVALID_LOGIN_MESSAGE));

        assertAll("невдалий вхід",
                () -> assertEquals("Invalid username/password", message.getText().trim()),
                () -> assertTrue(driver.findElements(LOGOUT_LINK).isEmpty(), "Вхід не мав виконатися"));

        submitLogin(LOGIN, PASSWORD);
        wait.until(ExpectedConditions.visibilityOfElementLocated(LOGOUT_LINK));
        assertTrue(driver.findElements(INVALID_LOGIN_MESSAGE).isEmpty(),
                "Повідомлення про помилку має зникнути після успішного входу");

        driver.findElement(LOGOUT_LINK).click();
    }
}
