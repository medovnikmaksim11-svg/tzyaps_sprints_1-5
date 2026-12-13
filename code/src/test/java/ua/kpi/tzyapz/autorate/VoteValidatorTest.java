package ua.kpi.tzyapz.autorate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Юніт-тести VoteValidator: один голос на модель (BL-30), оцінка (BL-40),
 * довжина коментаря (BL-50), стоп-список (BL-80).
 */
@Tag("unit")
@DisplayName("VoteValidator — перевірка голосу (BL-30, BL-40, BL-50, BL-80)")
class VoteValidatorTest {

    private VoteValidator validator;
    private List<Vote> existing;

    @BeforeEach
    void setUp() {
        validator = new VoteValidator();
        existing = List.of(new Vote("u1", "m1", 4, 2, "ok"));
    }

    @Test
    @DisplayName("BL-30: повторний голос того самого користувача за ту саму модель відхиляється")
    void sameUserSameModelRejected() {
        List<String> errors = validator.validate("u1", "m1", 4, "", existing);

        assertEquals(List.of("повторний голос"), errors);
    }

    // BUG-013: перевірка повтору порівнює лише userId — голос за іншу модель відхиляється
    @Test
    @DisplayName("BL-30: голос того самого користувача за іншу модель приймається")
    void sameUserOtherModelAccepted() {
        List<String> errors = validator.validate("u1", "m2", 4, "", existing);

        assertTrue(errors.isEmpty(), "Очікувався порожній перелік, отримано: " + errors);
    }

    @Test
    @DisplayName("BL-30: голос іншого користувача за ту саму модель приймається")
    void otherUserSameModelAccepted() {
        List<String> errors = validator.validate("u2", "m1", 4, "", existing);

        assertTrue(errors.isEmpty(), "Очікувався порожній перелік, отримано: " + errors);
    }

    // BUG-014: умова rating >= 5 відхиляє допустиму оцінку 5
    @ParameterizedTest(name = "BL-40: оцінка {0} допустима — {1}")
    @CsvSource({"0, false", "1, true", "4, true", "5, true", "6, false"})
    @DisplayName("BL-40: межі оцінки 1..5")
    void ratingBoundaries(int rating, boolean expectedValid) {
        List<String> errors = validator.validate("u9", "m9", rating, "", List.of());

        assertEquals(expectedValid, !errors.contains("оцінка поза межами 1..5"),
                "Оцінка " + rating + ", перелік порушень: " + errors);
    }

    @ParameterizedTest(name = "BL-50: коментар {0} символів допустимий — {1}")
    @CsvSource({"199, true", "200, true", "201, false"})
    @DisplayName("BL-50: довжина коментаря до 200 символів")
    void commentLengthBoundaries(int length, boolean expectedValid) {
        String comment = "a".repeat(length);

        List<String> errors = validator.validate("u9", "m9", 4, comment, List.of());

        assertEquals(expectedValid, !errors.contains("коментар задовгий"));
    }

    @ParameterizedTest(name = "BL-50: коментар [{0}] дозволено")
    @NullAndEmptySource
    void emptyOrNullCommentAccepted(String comment) {
        assertTrue(validator.isValid("u9", "m9", 4, comment, List.of()));
    }

    @ParameterizedTest(name = "BL-80: «{0}» містить стоп-слово — {1}")
    @CsvSource({
            "Not a car just SPAM, true",
            "spam!, true",
            "Купив у казино, true",
            "spammer, false",
            "Good car for city, false"
    })
    @DisplayName("BL-80: окреме слово зі стоп-списку без урахування регістру")
    void stopWords(String comment, boolean expected) {
        assertEquals(expected, validator.containsStopWord(comment));
    }

    @Test
    @DisplayName("BL-80: власний стоп-список через конструктор замінює стандартний")
    void customStopList() {
        VoteValidator custom = new VoteValidator(Set.of("Lemon"));

        assertAll("власний стоп-список",
                () -> assertTrue(custom.containsStopWord("a real lemon")),
                () -> assertFalse(custom.containsStopWord("spam")));
    }

    @Test
    @DisplayName("BL-80: null замість стоп-списку → IllegalArgumentException")
    void nullStopListThrows() {
        assertThrows(IllegalArgumentException.class, () -> new VoteValidator(null));
    }

    @Test
    @DisplayName("Розд. 5: null замість userId → IllegalArgumentException")
    void nullUserIdThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> validator.validate(null, "m1", 4, "", List.of()));
    }

    @Test
    @DisplayName("BL-40, BL-50, BL-80: усі порушення повертаються разом")
    void allViolationsReported() {
        String comment = "spam " + "a".repeat(200);

        List<String> errors = validator.validate("u9", "m9", 0, comment, List.of());

        assertAll("три порушення",
                () -> assertTrue(errors.contains("оцінка поза межами 1..5")),
                () -> assertTrue(errors.contains("коментар задовгий")),
                () -> assertTrue(errors.contains("недопустиме слово")),
                () -> assertEquals(3, errors.size()));
    }
}
