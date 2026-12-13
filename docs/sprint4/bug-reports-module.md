# Звіти про дефекти модуля — спринт 4 (дзеркало GitHub Issues, мітка `module`)

---

## BUG-011: RatingAggregator.average округлює вниз (DOWN) замість HALF_UP: 4,75 → 4,7 замість 4,8

**Bug ID:** BUG-011
**Severity:** Major     **Priority:** P3
**Linked:** test RatingAggregatorTest#averageRoundsHalfUp; requirement BL-10 (SRS 1.1)

### Description
BL-10 (SRS 1.1): рейтинг округлюється до 0,1 за правилом HALF_UP. Метод використовує RoundingMode.DOWN, тому значення з п'ятіркою в другому знаку занижуються на 0,1: 19/4 = 4,75 → 4,7 (очікувано 4,8), 17/4 = 4,25 → 4,2 (очікувано 4,3). Severity Major: рейтинг — головна цінність продукту, систематичне заниження змінює порядок моделей у топі. P3: інших тестів не блокує.

### Steps to reproduce
1. Клонувати репозиторій, перейти в папку `code/`.
2. Виконати `mvn test -Dtest=RatingAggregatorTest#averageRoundsHalfUp`.
3. Переглянути `target/surefire-reports/` або вивід консолі.

Вхідні дані тесту: `votes = [Vote(rating=5, reputation=3), Vote(rating=4, reputation=1)]`

### Actual result
average(votes) = 4.7

### Expected result
4.8 (Σ = 5×3 + 4×1 = 19; Σваг = 4; 19/4 = 4,75 → HALF_UP 4,8) — за BL-10 (SRS 1.1).

### Environment
autorate-module 1.0.0 (v1); JDK 17 (Temurin); Maven 3.9; JUnit 5.10.2; Windows 10 21H2. Репозиторій: https://github.com/medovnikmaksim11-svg/tzyaps_sprints_1-5, папка code/

### Attachments
Вивід тесту — `docs/sprint4/surefire-summary.md`, рядок BUG-011.

**Reporter:** Медовник М. А. · **Status:** New · **Reviewer:** Медовник М. А. (самоперевірка за 7 правилами), 10.12.2026

---

## BUG-012: RatingAggregator.topN не включає модель рівно з 3 голосами (фільтр votes > 3 замість ≥ 3)

**Bug ID:** BUG-012
**Severity:** Major     **Priority:** P3
**Linked:** test RatingAggregatorTest#topNVoteThreshold; requirement BL-20, F-130 (SRS 1.1)

### Description
BL-20 (SRS 1.1): модель потрапляє у список лише з ≥3 голосами. Фільтр `model.votes() > MIN_VOTES` відкидає моделі рівно з 3 голосами. Severity Major: моделі з мінімально достатньою кількістю голосів зникають із рейтингу тижня. P3.

### Steps to reproduce
1. Клонувати репозиторій, перейти в папку `code/`.
2. Виконати `mvn test -Dtest=RatingAggregatorTest#topNVoteThreshold`.
3. Переглянути `target/surefire-reports/` або вивід консолі.

Вхідні дані тесту: `models = [CarModel("Audi", "A4", 4.5, votes=3)], n = 10`

### Actual result
topN(models, 10) = [] (порожній список)

### Expected result
[Audi A4] — модель із 3 голосами входить до топу — за BL-20 (SRS 1.1).

### Environment
autorate-module 1.0.0 (v1); JDK 17 (Temurin); Maven 3.9; JUnit 5.10.2; Windows 10 21H2. Репозиторій: https://github.com/medovnikmaksim11-svg/tzyaps_sprints_1-5, папка code/

### Attachments
Вивід тесту — `docs/sprint4/surefire-summary.md`, рядок BUG-012.

**Reporter:** Медовник М. А. · **Status:** New · **Reviewer:** Медовник М. А. (самоперевірка за 7 правилами), 10.12.2026

---

## BUG-013: VoteValidator.validate відхиляє голос користувача за ІНШУ модель як «повторний голос»

**Bug ID:** BUG-013
**Severity:** Critical     **Priority:** P3
**Linked:** test VoteValidatorTest#sameUserOtherModelAccepted; requirement BL-30, F-100 (SRS 1.1)

### Description
BL-30 (SRS 1.1): відхиляється лише голос із тією самою парою (userId, modelId). Метод перевіряє тільки userId, тож користувач, який уже проголосував за одну модель, не може голосувати за жодну іншу. Severity Critical: блокується ключова функція продукту — голосування за моделі. P3: інших тестів не блокує.

### Steps to reproduce
1. Клонувати репозиторій, перейти в папку `code/`.
2. Виконати `mvn test -Dtest=VoteValidatorTest#sameUserOtherModelAccepted`.
3. Переглянути `target/surefire-reports/` або вивід консолі.

Вхідні дані тесту: `existingVotes = [Vote("u1", "m1", 4, 2, "ok")]; validate("u1", "m2", 4, "", existingVotes)`

### Actual result
["повторний голос"]

### Expected result
[] — голос прийнято (інша модель) — за BL-30 (SRS 1.1).

### Environment
autorate-module 1.0.0 (v1); JDK 17 (Temurin); Maven 3.9; JUnit 5.10.2; Windows 10 21H2. Репозиторій: https://github.com/medovnikmaksim11-svg/tzyaps_sprints_1-5, папка code/

### Attachments
Вивід тесту — `docs/sprint4/surefire-summary.md`, рядок BUG-013.

**Reporter:** Медовник М. А. · **Status:** New · **Reviewer:** Медовник М. А. (самоперевірка за 7 правилами), 10.12.2026

---

## BUG-014: VoteValidator.validate відхиляє оцінку 5 як «оцінка поза межами 1..5»

**Bug ID:** BUG-014
**Severity:** Major     **Priority:** P3
**Linked:** test VoteValidatorTest#ratingBoundaries; requirement BL-40 (SRS 1.1)

### Description
BL-40 (SRS 1.1): оцінка — ціле від 1 до 5 включно. Умова `rating >= 5` відхиляє верхню межу 5. Оцінки 1 і 4 приймаються, 0 і 6 — відхиляються правильно. Severity Major: користувачі не можуть поставити найвищу оцінку, рейтинги всіх моделей занижуються. P3.

### Steps to reproduce
1. Клонувати репозиторій, перейти в папку `code/`.
2. Виконати `mvn test -Dtest=VoteValidatorTest#ratingBoundaries`.
3. Переглянути `target/surefire-reports/` або вивід консолі.

Вхідні дані тесту: `validate("u9", "m9", 5, "", [])`

### Actual result
["оцінка поза межами 1..5"]

### Expected result
[] — оцінка 5 допустима — за BL-40 (SRS 1.1).

### Environment
autorate-module 1.0.0 (v1); JDK 17 (Temurin); Maven 3.9; JUnit 5.10.2; Windows 10 21H2. Репозиторій: https://github.com/medovnikmaksim11-svg/tzyaps_sprints_1-5, папка code/

### Attachments
Вивід тесту — `docs/sprint4/surefire-summary.md`, рядок BUG-014.

**Reporter:** Медовник М. А. · **Status:** New · **Reviewer:** Медовник М. А. (самоперевірка за 7 правилами), 10.12.2026

---

## BUG-015: ModelSearch.search повертає весь каталог на порожній, пробільний або null-запит

**Bug ID:** BUG-015
**Severity:** Minor     **Priority:** P3
**Linked:** test ModelSearchTest#blankQueryGivesEmptyResult; requirement BL-60 (SRS 1.1)

### Description
BL-60 (SRS 1.1): порожній або пробільний запит дає порожній результат. Метод для null, "" і "   " повертає копію всього каталогу. Severity Minor: пошук працює для непорожніх запитів, але порожній запит показує всі моделі всупереч вимозі. P3.

### Steps to reproduce
1. Клонувати репозиторій, перейти в папку `code/`.
2. Виконати `mvn test -Dtest=ModelSearchTest#blankQueryGivesEmptyResult`.
3. Переглянути `target/surefire-reports/` або вивід консолі.

Вхідні дані тесту: `catalog = [Lamborghini Diablo, Ferrari F40, Lamborghini Countach]; search("   ", catalog)`

### Actual result
список із 3 моделей (весь каталог)

### Expected result
порожній список — за BL-60 (SRS 1.1).

### Environment
autorate-module 1.0.0 (v1); JDK 17 (Temurin); Maven 3.9; JUnit 5.10.2; Windows 10 21H2. Репозиторій: https://github.com/medovnikmaksim11-svg/tzyaps_sprints_1-5, папка code/

### Attachments
Вивід тесту — `docs/sprint4/surefire-summary.md`, рядок BUG-015.

**Reporter:** Медовник М. А. · **Status:** New · **Reviewer:** Медовник М. А. (самоперевірка за 7 правилами), 10.12.2026

---

## BUG-016: ModelSearch.sortByRating сортує за ЗРОСТАННЯМ рейтингу замість спадання

**Bug ID:** BUG-016
**Severity:** Major     **Priority:** P3
**Linked:** test ModelSearchTest#sortByRatingDescending; requirement BL-70 (SRS 1.1)

### Description
BL-70 (SRS 1.1): новий список упорядковано за рейтингом за спаданням. Компаратор не обернено (немає reversed()), тож найгірші моделі стоять першими. Severity Major: результати пошуку «за рейтингом» показуються у зворотному порядку. P3.

### Steps to reproduce
1. Клонувати репозиторій, перейти в папку `code/`.
2. Виконати `mvn test -Dtest=ModelSearchTest#sortByRatingDescending`.
3. Переглянути `target/surefire-reports/` або вивід консолі.

Вхідні дані тесту: `catalog = [Diablo 4.6, F40 4.2, Countach 4.9]; sortByRating(catalog)`

### Actual result
[F40 4.2, Diablo 4.6, Countach 4.9]

### Expected result
[Countach 4.9, Diablo 4.6, F40 4.2] — за BL-70 (SRS 1.1).

### Environment
autorate-module 1.0.0 (v1); JDK 17 (Temurin); Maven 3.9; JUnit 5.10.2; Windows 10 21H2. Репозиторій: https://github.com/medovnikmaksim11-svg/tzyaps_sprints_1-5, папка code/

### Attachments
Вивід тесту — `docs/sprint4/surefire-summary.md`, рядок BUG-016.

**Reporter:** Медовник М. А. · **Status:** New · **Reviewer:** Медовник М. А. (самоперевірка за 7 правилами), 10.12.2026
