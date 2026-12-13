# Протокол запуску (Surefire)

| Параметр | Значення |
|---|---|
| Дата і час | 13.12.2026, 16:48 (юніт) і 16:56 (UI) |
| Машина | Windows 10 21H2; JDK 17.0.18 (Eclipse Temurin); Apache Maven 3.10.3; Chrome 158.0.8127.108 |
| Модуль | autorate-module 1.0.0 (v1) |
| Команда 1 | `mvn clean test` |
| Результат 1 | `Tests run: 52, Failures: 9, Errors: 0, Skipped: 0` · `BUILD FAILURE` (очікувано: 9 червоних запусків = 6 зареєстрованих дефектів модуля); час 9,965 с |
| Команда 2 | `mvn test -Dgroups=ui -DexcludedGroups=none` |
| Результат 2 | `Tests run: 5, Failures: 0, Errors: 0, Skipped: 0` · `BUILD SUCCESS`; час 43,075 с |

## Червоні тести на v1 і дефекти

| Тест | Запусків failed | Повідомлення JUnit | Дефект |
|---|---|---|---|
| RatingAggregatorTest#averageRoundsHalfUp | 2 з 3 | `expected: <4.8> but was: <4.7>`; `expected: <4.3> but was: <4.2>` | BUG-011 |
| RatingAggregatorTest#topNVoteThreshold | 1 з 3 | `[3, true] expected: <true> but was: <false>` | BUG-012 |
| VoteValidatorTest#sameUserOtherModelAccepted | 1 | `Очікувався порожній перелік, отримано: [повторний голос]` | BUG-013 |
| VoteValidatorTest#ratingBoundaries | 1 з 5 | `Оцінка 5, перелік порушень: [оцінка поза межами 1..5]` | BUG-014 |
| ModelSearchTest#blankQueryGivesEmptyResult | 3 з 3 | `Очікувався порожній результат, отримано моделей: 3` | BUG-015 |
| ModelSearchTest#sortByRatingDescending | 1 | `iterable contents differ at index [0], expected: <…Countach…> but was: <…F40…>` | BUG-016 |

Усі інші юніт-тести (43 запуски) і UI-тести — зелені.

## Історія стабілізації UI-тестів

| Прогін | Результат | Причина / виправлення |
|---|---|---|
| 1 (16:52) | 5 тестів: 3 passed, 2 errors | `LoginTest#successfulLoginOnMakePage` — `NoSuchElementException` для `a[href^='/make/']`: дані головної довантажуються асинхронно, пошук без очікування. `RegistrationTest#passwordWithoutSymbolRejected` — `TimeoutException`: локатор за класом `alert-danger` не відповідав розмітці. Виправлено: явне очікування `elementToBeClickable(a[href*='/make/'])`; локатор повідомлення за текстом `//*[contains(text(),'did not conform')]` |
| 2 (16:56) | 5 passed | — |

Попередження `Unable to find CDP implementation matching 158` у виводі не впливають на результат: тести не використовують DevTools Protocol, а версія `selenium-devtools` для Chrome 158 у Selenium 4.21 відсутня.
