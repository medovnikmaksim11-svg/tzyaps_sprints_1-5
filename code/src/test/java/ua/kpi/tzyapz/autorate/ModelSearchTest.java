package ua.kpi.tzyapz.autorate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Юніт-тести ModelSearch: пошук за префіксом (BL-60) і сортування за рейтингом (BL-70).
 */
@Tag("unit")
@DisplayName("ModelSearch — пошук (BL-60) і сортування (BL-70)")
class ModelSearchTest {

    private ModelSearch search;
    private CarModel diablo;
    private CarModel countach;
    private CarModel f40;
    private List<CarModel> catalog;

    @BeforeEach
    void setUp() {
        search = new ModelSearch();
        diablo = new CarModel("Lamborghini", "Diablo", 4.6, 12);
        f40 = new CarModel("Ferrari", "F40", 4.2, 8);
        countach = new CarModel("Lamborghini", "Countach", 4.9, 5);
        catalog = List.of(diablo, f40, countach);
    }

    @ParameterizedTest(name = "BL-60: запит «{0}» знаходить обидві моделі Lamborghini")
    @ValueSource(strings = {"lam", "LAM", "Lamborghini"})
    void prefixOfMakeIgnoresCase(String query) {
        List<CarModel> found = search.search(query, catalog);

        assertIterableEquals(List.of(diablo, countach), found);
    }

    @Test
    @DisplayName("BL-60: префікс назви моделі «f4» знаходить F40")
    void prefixOfModelName() {
        assertIterableEquals(List.of(f40), search.search("f4", catalog));
    }

    @Test
    @DisplayName("BL-60: «iablo» не є префіксом — результат порожній")
    void infixDoesNotMatch() {
        assertTrue(search.search("iablo", catalog).isEmpty());
    }

    // BUG-015: порожній / пробільний запит повертає весь каталог замість порожнього результату
    @ParameterizedTest(name = "BL-60: запит [{0}] → порожній результат")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void blankQueryGivesEmptyResult(String query) {
        List<CarModel> found = search.search(query, catalog);

        assertTrue(found.isEmpty(), "Очікувався порожній результат, отримано моделей: " + found.size());
    }

    @Test
    @DisplayName("BL-60: null замість каталогу → IllegalArgumentException")
    void searchNullModelsThrows() {
        assertThrows(IllegalArgumentException.class, () -> search.search("lam", null));
    }

    // BUG-016: сортування за зростанням замість спадання
    @Test
    @DisplayName("BL-70: сортування за рейтингом за спаданням")
    void sortByRatingDescending() {
        List<CarModel> sorted = search.sortByRating(catalog);

        assertIterableEquals(List.of(countach, diablo, f40), sorted);
    }

    @Test
    @DisplayName("BL-70: вхідний список не змінюється, повертається новий список")
    void sortDoesNotModifyInput() {
        List<CarModel> input = new ArrayList<>(catalog);

        List<CarModel> sorted = search.sortByRating(input);

        assertAll("незмінність входу",
                () -> assertIterableEquals(catalog, input),
                () -> assertNotSame(input, sorted));
    }

    @Test
    @DisplayName("BL-70: null замість каталогу → IllegalArgumentException")
    void sortNullModelsThrows() {
        assertThrows(IllegalArgumentException.class, () -> search.sortByRating(null));
    }
}
