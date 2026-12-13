# Автотести «АвтоРейт»: JUnit 5 + Selenium WebDriver (спринт 4)

Maven-проєкт: модуль бізнес-логіки `autorate-module` (`src/main/java`, зараз версія 2.0.0; у спринті 4 — 1.0.0) + юніт-тести модуля + UI-тести demo-застосунку https://buggy.justtestit.org.
Автор усіх тестів: Медовник Максим Андрійович.

## 1. Вимоги до робочого місця

| Що | Версія | Як перевірити |
|---|---|---|
| JDK (Eclipse Temurin) | 17 | `java -version` → `openjdk version "17.…"` |
| Apache Maven | 3.9 | `mvn -v` → рядок `Java version: 17.…` |
| Google Chrome | актуальна | драйвер не потрібен — його завантажує Selenium Manager |
| IntelliJ IDEA Community | актуальна (необов'язково) | |

Для першого збирання потрібен інтернет (Maven завантажує залежності), для UI-тестів — доступ до demo.

## 2. Збирання і запуск

Усі команди — з папки `code/` (де лежить `pom.xml`).

```bash
# юніт-тести модуля (UI-тести з тегом "ui" за замовчуванням виключені)
mvn clean test

# лише UI-тести (Chrome у headless-режимі)
mvn test -Dgroups=ui -DexcludedGroups=none

# усі тести разом: юніт + UI
mvn test -DexcludedGroups=none

# UI-тест із видимим браузером (для демо)
mvn test -Dgroups=ui -DexcludedGroups=none -Dtest=LoginTest -Dheaded=true

# інший обліковий запис demo
mvn test -Dgroups=ui -DexcludedGroups=none -Dautorate.login=<логін> -Dautorate.password=<пароль>
```

**Очікуваний результат на модулі v2 (поточний стан):** `Tests run: 52, Failures: 5` — 5 червоних запусків у 3 тест-методах, кожен відповідає відкритому дефекту: BUG-012 і BUG-015 (Reopened), BUG-017 (регресія v2). Тому `mvn clean test` завершується `BUILD FAILURE` — так і має бути, доки модуль не виправлено. На модулі v1 (спринт 4) було `52 / 9` — дефекти BUG-011…BUG-016. UI-тести мають проходити повністю (5/5).

Звіти Surefire: `target/surefire-reports/` (`*.txt` — підсумок по класу, `TEST-*.xml` — повний перелік). Підсумки запусків: v1 — `../docs/sprint4/surefire-summary.md`, `../docs/sprint5/surefire-v1/`; v2 — `../docs/sprint5/surefire-v2/`.

## 3. Структура

```
code/
├── pom.xml                         # JDK 17, JUnit 5.10.2, Selenium 4.21.0, Surefire 3.2.5
├── selenium-ide/
│   ├── autorate.side               # проєкт Selenium IDE (TC-011, TC-008)
│   └── export/                     # Java-експорт із Selenium IDE (довідково, не збирається)
└── src/
    ├── main/java/ua/kpi/tzyapz/autorate/      # модуль v2: RatingAggregator, VoteValidator, ModelSearch, Vote, CarModel
    └── test/java/ua/kpi/tzyapz/autorate/
        ├── RatingAggregatorTest.java          # BL-10, BL-20
        ├── VoteValidatorTest.java             # BL-30, BL-40, BL-50, BL-80
        ├── ModelSearchTest.java               # BL-60, BL-70
        └── ui/
            ├── BaseUiTest.java                # спільний життєвий цикл браузера
            ├── LoginTest.java                 # TC-010, TC-011
            ├── RegistrationTest.java          # TC-008, TC-005
            └── OverallRatingTest.java         # TC-014
```

У спринті 5 вміст `src/main/java` замінено на модуль v2 без жодних змін у тестах — це і є регресійний прогін.

## 4. Типові проблеми

- `invalid target release: 17` — Maven бачить не той JDK: задайте `JAVA_HOME` на JDK 17 (`mvn -v` має показати 17).
- UI-тести не запускаються — забули `-DexcludedGroups=none`.
- `SessionNotCreatedException` — Selenium Manager не завантажив драйвер: перевірте інтернет і наявність Chrome.
- Кирилиця у консолі Windows як `????` — виконайте `chcp 65001` або запускайте з IntelliJ IDEA.
- `TimeoutException` в UI-тесті — demo недоступне або змінилася розмітка: відкрийте сторінку вручну, перевірте локатор у DevTools (див. `../docs/sprint4/ui-scenarios.md`).
