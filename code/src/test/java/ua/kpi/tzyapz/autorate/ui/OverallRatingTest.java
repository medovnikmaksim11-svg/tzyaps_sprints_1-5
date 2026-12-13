package ua.kpi.tzyapz.autorate.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** WebDriver-тест сторінки загального рейтингу за TC-014 (F-70). */
@DisplayName("UI: сторінка загального рейтингу")
class OverallRatingTest extends BaseUiTest {

    private static final By HEADERS = By.cssSelector("table thead th");
    private static final By ROWS = By.cssSelector("table tbody tr");

    @Test
    @DisplayName("TC-014 (F-70): стовпці таблиці і порядок за рангом")
    void overallTableColumnsAndRankOrder() {
        openPage("/overall");
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(ROWS, 0));

        List<String> headers = new ArrayList<>();
        for (WebElement th : driver.findElements(HEADERS)) {
            headers.add(th.getText().trim());
        }
        assertAll("заголовки стовпців F-70",
                () -> assertTrue(headers.contains("Make"), "Make: " + headers),
                () -> assertTrue(headers.contains("Model"), "Model: " + headers),
                () -> assertTrue(headers.contains("Rank"), "Rank: " + headers),
                () -> assertTrue(headers.contains("Votes"), "Votes: " + headers),
                () -> assertTrue(headers.contains("Engine"), "Engine: " + headers),
                () -> assertTrue(headers.contains("Comments"), "Comments: " + headers));

        int rankColumn = headers.indexOf("Rank");
        List<WebElement> rows = driver.findElements(ROWS);
        int previous = 0;
        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            int rank = Integer.parseInt(cells.get(rankColumn).getText().trim());
            assertTrue(rank > previous, "Ранг має зростати зверху вниз: " + previous + " → " + rank);
            previous = rank;
        }
    }
}
