package ua.kpi.tzyapz.autorate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Юніт-тести RatingAggregator: зважене середнє (BL-10) і Top-N (BL-20).
 * Очікувані значення обчислено вручну за SRS 1.1, а не взято з поведінки коду.
 */
@Tag("unit")
@DisplayName("RatingAggregator — рейтинг (BL-10) і Top-N (BL-20)")
class RatingAggregatorTest {

    private RatingAggregator aggregator;

    @BeforeEach
    void setUp() {
        aggregator = new RatingAggregator();
    }

    private static Vote vote(int rating, int reputation) {
        return new Vote("u" + rating + reputation, "m1", rating, reputation, "");
    }

    @Test
    @DisplayName("BL-10: (5×2 + 3×1) / 3 = 4,333… → 4,3")
    void weightedAverageOfTwoVotes() {
        List<Vote> votes = List.of(vote(5, 2), vote(3, 1));

        double rating = aggregator.average(votes);

        assertEquals(4.3, rating, 1e-9);
    }

    // BUG-011: модуль округлює RoundingMode.DOWN замість HALF_UP — тест червоний на v1
    @ParameterizedTest(name = "BL-10: оцінки {0}×{1} і {2}×{3} → {4}")
    @CsvSource({
            "5, 3, 4, 1, 4.8",   // 19/4 = 4,75 → HALF_UP 4,8 (межа округлення)
            "5, 1, 4, 3, 4.3",   // 17/4 = 4,25 → HALF_UP 4,3
            "4, 1, 4, 3, 4.0"    // однакові оцінки → 4,0
    })
    @DisplayName("BL-10: округлення до 0,1 за правилом HALF_UP")
    void averageRoundsHalfUp(int r1, int w1, int r2, int w2, double expected) {
        List<Vote> votes = List.of(vote(r1, w1), vote(r2, w2));

        double rating = aggregator.average(votes);

        assertEquals(expected, rating, 1e-9);
    }

    @Test
    @DisplayName("BL-10: порожній список голосів → 0,0")
    void emptyVotesGiveZero() {
        assertEquals(0.0, aggregator.average(List.of()), 1e-9);
    }

    @Test
    @DisplayName("BL-10: null замість колекції → IllegalArgumentException")
    void nullVotesThrow() {
        assertThrows(IllegalArgumentException.class, () -> aggregator.average(null));
    }

    @ParameterizedTest(name = "BL-10: оцінка {0} поза 1..5 → виняток")
    @ValueSource(ints = {0, 6})
    void ratingOutOfRangeThrows(int rating) {
        List<Vote> votes = List.of(new Vote("u1", "m1", rating, 1, ""));

        assertThrows(IllegalArgumentException.class, () -> aggregator.average(votes));
    }

    @ParameterizedTest(name = "BL-10: репутація {0} поза 1..3 → виняток")
    @ValueSource(ints = {0, 4})
    void reputationOutOfRangeThrows(int reputation) {
        List<Vote> votes = List.of(new Vote("u1", "m1", 4, reputation, ""));

        assertThrows(IllegalArgumentException.class, () -> aggregator.average(votes));
    }

    // BUG-012: фільтр votes > MIN_VOTES замість ≥ 3 — модель із 3 голосами не потрапляє в топ
    @ParameterizedTest(name = "BL-20: модель із {0} голосами у топі — {1}")
    @CsvSource({"2, false", "3, true", "4, true"})
    @DisplayName("BL-20: поріг входження — щонайменше 3 голоси")
    void topNVoteThreshold(int votes, boolean expectedInTop) {
        List<CarModel> models = List.of(new CarModel("Audi", "A4", 4.5, votes));

        List<CarModel> top = aggregator.topN(models, 10);

        assertEquals(expectedInTop, !top.isEmpty());
    }

    @Test
    @DisplayName("BL-20: топ за рейтингом за спаданням, рівні — за повною назвою без урахування регістру")
    void topNOrdersByRatingThenName() {
        CarModel bmw = new CarModel("bmw", "X5", 4.5, 10);
        CarModel audi = new CarModel("Audi", "A4", 4.5, 10);
        CarModel fiat = new CarModel("Fiat", "Uno", 4.9, 10);

        List<CarModel> top = aggregator.topN(List.of(bmw, fiat, audi), 3);

        assertIterableEquals(List.of(fiat, audi, bmw), top);
    }

    @Test
    @DisplayName("BL-20: повертає не більше ніж n моделей")
    void topNLimitsSize() {
        List<CarModel> models = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            models.add(new CarModel("Make" + i, "M", 3.0 + i * 0.1, 10));
        }

        List<CarModel> top = aggregator.topN(models, 2);

        assertAll("топ-2",
                () -> assertEquals(2, top.size()),
                () -> assertEquals("Make4", top.get(0).make()),
                () -> assertEquals("Make3", top.get(1).make()));
    }

    @ParameterizedTest(name = "BL-20: n = {0} → порожній список")
    @ValueSource(ints = {0, -1})
    void nonPositiveNGivesEmptyList(int n) {
        List<CarModel> models = List.of(new CarModel("Audi", "A4", 4.5, 10));

        assertTrue(aggregator.topN(models, n).isEmpty());
    }

    @Test
    @DisplayName("BL-20: null замість колекції → IllegalArgumentException")
    void topNNullModelsThrow() {
        assertThrows(IllegalArgumentException.class, () -> aggregator.topN(null, 3));
    }
}
