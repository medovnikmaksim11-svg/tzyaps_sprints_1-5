# Спринт 4 «Автоматизація» — Досьє якості v4

**Продукт:** «АвтоРейт» · **Виконавець:** Медовник Максим Андрійович · **Код:** `../../code/` (інструкція — `code/README.md`)
**Трекер:** GitHub Issues, мітки `sprint:4`, `module` — https://github.com/medovnikmaksim11-svg/tzyaps_sprints_1-5/issues?q=label%3Amodule

| Файл | Зміст |
|---|---|
| `coverage-matrix.md` | Матриця «BL-вимога → правило → тести», code review |
| `ui-scenarios.md` | UI-сценарії: TC → кроки, локатори, очікування, тест-метод; Selenium IDE |
| `surefire-summary.md` | Протокол запуску |
| `bug-reports-module.md` | Звіти про дефекти модуля (дзеркало Issues) |
| `task-board.md`, `retro.md` | Таблиця задач, протокол ретро |

## Норматив (команда з 3 осіб — мінімальний; виконано однією особою)

| Норматив | План | Факт |
|---|---|---|
| Юніт-тестів JUnit 5 (параметризований метод = 1) | ≥12 | 30 |
| UI-сценаріїв WebDriver | ≥4 | 5 (TC-005, TC-008, TC-010, TC-011, TC-014) |
| Знайдених дефектів модуля із 6 закладених | ≥3 | 6 |
| Юніт-тестів на особу | ≥3 | 30 |
| Сценаріїв Selenium IDE | 1–2 | 2 (TC-011, TC-008) |

## Дефекти модуля v1

| Bug ID | Заголовок | Вимога | Тест | Severity |
|---|---|---|---|---|
| BUG-011 | RatingAggregator.average округлює вниз (DOWN) замість HALF_UP: 4,75 → 4,7 замість 4,8 | BL-10 | `RatingAggregatorTest#averageRoundsHalfUp` | Major |
| BUG-012 | RatingAggregator.topN не включає модель рівно з 3 голосами (фільтр votes > 3 замість ≥ 3) | BL-20, F-130 | `RatingAggregatorTest#topNVoteThreshold` | Major |
| BUG-013 | VoteValidator.validate відхиляє голос користувача за ІНШУ модель як «повторний голос» | BL-30, F-100 | `VoteValidatorTest#sameUserOtherModelAccepted` | Critical |
| BUG-014 | VoteValidator.validate відхиляє оцінку 5 як «оцінка поза межами 1..5» | BL-40 | `VoteValidatorTest#ratingBoundaries` | Major |
| BUG-015 | ModelSearch.search повертає весь каталог на порожній, пробільний або null-запит | BL-60 | `ModelSearchTest#blankQueryGivesEmptyResult` | Minor |
| BUG-016 | ModelSearch.sortByRating сортує за ЗРОСТАННЯМ рейтингу замість спадання | BL-70 | `ModelSearchTest#sortByRatingDescending` | Major |

Пріоритет усіх — P3: жоден не блокує виконання інших тестів.

## Висновок про стан модуля v1

Модуль **не готовий до використання** у функції «рейтинг тижня»: з 8 правил BL-10…BL-80 порушено 6 (BL-10, BL-20, BL-30, BL-40, BL-60, BL-70). Найсерйозніший дефект — BUG-013: користувач може проголосувати лише за одну модель взагалі. Правила BL-50 (довжина коментаря) і BL-80 (стоп-список) реалізовано правильно — на відміну від demo-застосунку, де ці перевірки відсутні (BUG-005, BUG-006 спринта 3). Набір із 30 тестів готовий до регресії на модулі v2 у спринті 5.
