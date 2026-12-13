package ua.kpi.tzyapz.autorate.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.*;

/**
 * WebDriver-тести форми реєстрації (F-30, GUI-20). Обидва сценарії НЕ створюють облікових записів:
 * форма або не відправляється, або сервер відхиляє пароль.
 */
@DisplayName("UI: форма реєстрації")
class RegistrationTest extends BaseUiTest {

    private static final By REGISTER_BUTTON = By.xpath("//button[normalize-space()='Register']");

    private void fillForm(String login, String password, String confirm) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username"))).sendKeys(login);
        driver.findElement(By.id("firstName")).sendKeys("Test");
        driver.findElement(By.id("lastName")).sendKeys("Autotest");
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("confirmPassword")).sendKeys(confirm);
    }

    @Test
    @DisplayName("TC-008 (GUI-20): «Register» неактивна, доки паролі не збігаються")
    void registerDisabledWhilePasswordsDiffer() {
        openPage("/register");
        fillForm("mma-ui-" + System.currentTimeMillis(), "Test_122", "Test_123");

        WebElement mismatch = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space()='Passwords do not match']")));
        assertAll("паролі не збігаються",
                () -> assertTrue(mismatch.isDisplayed()),
                () -> assertFalse(driver.findElement(REGISTER_BUTTON).isEnabled(), "«Register» має бути неактивною"));

        WebElement confirm = driver.findElement(By.id("confirmPassword"));
        confirm.clear();
        confirm.sendKeys("Test_122");
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(REGISTER_BUTTON));
        assertTrue(button.isEnabled(), "Після виправлення паролів «Register» має стати активною");
    }

    @Test
    @DisplayName("TC-005 (F-30): пароль без спецсимволу відхиляється з повідомленням")
    void passwordWithoutSymbolRejected() {
        openPage("/register");
        fillForm("mma-ui-" + System.currentTimeMillis(), "Test1222", "Test1222");

        wait.until(ExpectedConditions.elementToBeClickable(REGISTER_BUTTON)).click();
        // повідомлення сервера: «InvalidPasswordException: Password did not conform with policy: …»
        WebElement error = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'did not conform')]")));

        assertTrue(error.getText().contains("symbol"),
                "Очікувалося повідомлення про спецсимвол, отримано: " + error.getText());
    }
}
