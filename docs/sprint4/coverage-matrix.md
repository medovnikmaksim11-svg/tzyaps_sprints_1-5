# Матриця покриття «BL-вимога → правило → тести»

**Продукт:** «АвтоРейт»·  
**Модуль:** autorate-module 1.0.0 (v1)·  
**Еталон:** SRS 1.1, розділ 5·  
**Автор тестів:** Медовник М. А.
**Рецензент:** Медовник М. А. — самоперевірка за чек-листом 5.3 (команда з однієї особи, перехресне рецензування неможливе; див. статут, п. 1.3).

Позначення результату на v1: ✅ — проходить; ❌ — падає, дефект зареєстровано.

| BL | Правило | Тест-клас#метод | Дані (граничні значення) | v1 | Дефект |
|---|---|---|---|---|---|
| BL-10 | Зважене середнє Σ(оцінка×репутація)/Σ(репутацій) | RatingAggregatorTest#weightedAverageOfTwoVotes | 5×2, 3×1 → 4,3 | ✅ | — |
| BL-10 | Округлення до 0,1 HALF_UP | RatingAggregatorTest#averageRoundsHalfUp (параметризований) | 4,75 → 4,8; 4,25 → 4,3; 4,0 → 4,0 | ❌ (2 з 3) | BUG-011 |
| BL-10 | Порожній список → 0,0 | RatingAggregatorTest#emptyVotesGiveZero | [] | ✅ | — |
| BL-10 | null → IllegalArgumentException | RatingAggregatorTest#nullVotesThrow | null | ✅ | — |
| BL-10 | Оцінка поза 1..5 → виняток | RatingAggregatorTest#ratingOutOfRangeThrows (параметризований) | 0, 6 | ✅ | — |
| BL-10 | Репутація поза 1..3 → виняток | RatingAggregatorTest#reputationOutOfRangeThrows (параметризований) | 0, 4 | ✅ | — |
| BL-20 | Поріг ≥ 3 голоси | RatingAggregatorTest#topNVoteThreshold (параметризований) | 2 → ні; 3 → так; 4 → так | ❌ (1 з 3) | BUG-012 |
| BL-20 | Порядок: рейтинг ↓, рівні — за повною назвою без регістру | RatingAggregatorTest#topNOrdersByRatingThenName | 4,9 / 4,5 «Audi A4» / 4,5 «bmw X5» | ✅ | — |
| BL-20 | Не більше n моделей | RatingAggregatorTest#topNLimitsSize | 5 моделей, n = 2 | ✅ | — |
| BL-20 | n ≤ 0 → порожній список | RatingAggregatorTest#nonPositiveNGivesEmptyList (параметризований) | 0, −1 | ✅ | — |
| BL-20 | null → виняток | RatingAggregatorTest#topNNullModelsThrow | null | ✅ | — |
| BL-30 | Повтор (той самий userId і modelId) відхиляється | VoteValidatorTest#sameUserSameModelRejected | u1/m1 при наявному u1/m1 | ✅ | — |
| BL-30 | Той самий користувач, інша модель — приймається | VoteValidatorTest#sameUserOtherModelAccepted | u1/m2 при наявному u1/m1 | ❌ | BUG-013 |
| BL-30 | Інший користувач, та сама модель — приймається | VoteValidatorTest#otherUserSameModelAccepted | u2/m1 | ✅ | — |
| BL-40 | Оцінка 1..5 | VoteValidatorTest#ratingBoundaries (параметризований) | 0, 1, 4, 5, 6 | ❌ (1 з 5: оцінка 5) | BUG-014 |
| BL-50 | Коментар до 200 символів | VoteValidatorTest#commentLengthBoundaries (параметризований) | 199, 200, 201 | ✅ | — |
| BL-50 | Порожній або null коментар дозволено | VoteValidatorTest#emptyOrNullCommentAccepted (параметризований) | null, "" | ✅ | — |
| BL-80 | Окреме стоп-слово без урахування регістру | VoteValidatorTest#stopWords (параметризований) | «SPAM», «spam!», «казино» — так; «spammer», звичайний текст — ні | ✅ | — |
| BL-80 | Власний стоп-список через конструктор | VoteValidatorTest#customStopList | {"Lemon"} | ✅ | — |
| BL-80 | null стоп-список → виняток | VoteValidatorTest#nullStopListThrows | null | ✅ | — |
| Розд. 5 | null userId → виняток | VoteValidatorTest#nullUserIdThrows | null | ✅ | — |
| BL-40, 50, 80 | Усі порушення повертаються разом | VoteValidatorTest#allViolationsReported | оцінка 0 + 205 символів із «spam» | ✅ | — |
| BL-60 | Префікс марки без регістру | ModelSearchTest#prefixOfMakeIgnoresCase (параметризований) | «lam», «LAM», «Lamborghini» | ✅ | — |
| BL-60 | Префікс назви моделі | ModelSearchTest#prefixOfModelName | «f4» | ✅ | — |
| BL-60 | Не префікс — нічого | ModelSearchTest#infixDoesNotMatch | «iablo» | ✅ | — |
| BL-60 | Порожній / пробільний запит → порожній результат | ModelSearchTest#blankQueryGivesEmptyResult (параметризований) | null, "", "   " | ❌ (3 з 3) | BUG-015 |
| BL-60 | null каталог → виняток | ModelSearchTest#searchNullModelsThrows | null | ✅ | — |
| BL-70 | Сортування за рейтингом за спаданням | ModelSearchTest#sortByRatingDescending | 4,6 / 4,2 / 4,9 | ❌ | BUG-016 |
| BL-70 | Вхідний список не змінюється, новий список | ModelSearchTest#sortDoesNotModifyInput | — | ✅ | — |
| BL-70 | null каталог → виняток | ModelSearchTest#sortNullModelsThrows | null | ✅ | — |

**Разом:** 30 тест-методів (52 запуски з урахуванням параметризованих) у 3 класах; кожен нетривіальний метод модуля (`average`, `topN`, `validate`, `isValid`, `containsStopWord`, конструктор `VoteValidator`, `search`, `sortByRating`) має тести. На v1 падають 6 методів (9 запусків) — 6 із 6 закладених дефектів.

Не покрито юніт-тестами: порядок рівних рейтингів у `sortByRating` — SRS 1.1 (BL-70) вимагає стабільного сортування, модуль сортує рівні за назвою. Розбіжність винесено як питання до замовника (чи правка SRS 1.1 дефекту №9 спринта 2 залишається чинною), тест не додано, щоб не створювати дефект за непідтвердженою вимогою.

## Code review (чек-лист 5.3)

| Тест-клас | Рецензент | Дата | Результат / зауваження |
|---|---|---|---|
| RatingAggregatorTest | Медовник М. А. (самоперевірка) | 10.12.2026 | 8/8 так. Очікувані значення округлення обчислено вручну за BL-10 (4,75 → 4,8), а не з коду |
| VoteValidatorTest | Медовник М. А. (самоперевірка) | 10.12.2026 | 8/8 так. Межі 0/1/5/6 і 199/200/201 — параметризовані тести |
| ModelSearchTest | Медовник М. А. (самоперевірка) | 10.12.2026 | 8/8 так |
| ExampleTest (зі стартового пакета) | Медовник М. А. | 10.12.2026 | Вилучено: дублював тести BL-10, BL-40, BL-60 без граничних значень |
| ui/LoginTest, RegistrationTest, OverallRatingTest | Медовник М. А. (самоперевірка) | 10.12.2026 | 8/8 так: немає Thread.sleep, лише явні очікування, локатори name/id/linkText і відносні XPath за текстом; кожен тест сам відкриває й закриває браузер |
