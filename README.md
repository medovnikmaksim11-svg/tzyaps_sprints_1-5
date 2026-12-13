# АвтоРейт — Досьє якості

Репозиторій відділу забезпечення якості продукту «АвтоРейт» (П5) з дисципліни «Технології забезпечення якості програмних засобів».
Виконавець: Медовник Максим Андрійович.

**Підсумок семестру:** версію 2 продукту оцінено як **NO-GO** — див. [звіт про якість](docs/sprint5/quality-report.pdf) і [презентацію](docs/sprint5/presentation.pdf).

**Трекер дефектів:** [GitHub Issues](https://github.com/medovnikmaksim11-svg/tzyaps_sprints_1-5/issues?q=is%3Aissue) — 18 дефектів (мітки `sprint:3`, `sprint:4`, `sprint:5`, `module`, `regression`); номер issue = номер BUG.

| Спринт | Інкремент | Місцезнаходження |
|---|---|---|
| 1 «Продукт і вимоги» | Досьє якості v1 — BPMN-моделі, беклог user stories | [`docs/sprint1/`](docs/sprint1/) |
| 2 «Аудит вимог і стратегія тестування» | Досьє якості v2 — реєстр дефектів SRS, SRS 1.1, план тестування | [`docs/sprint2/`](docs/sprint2/) |
| 3 «Тест-кейси та звіти про дефекти» | Досьє якості v3 — 27 тест-кейсів, журнал, 10 звітів | [`docs/sprint3/`](docs/sprint3/) |
| 4 «Автоматизація» | Досьє якості v4 — 30 юніт-тестів JUnit 5, 5 WebDriver-тестів, Selenium IDE | [`docs/sprint4/`](docs/sprint4/), [`code/`](code/) |
| 5 «Регресія і звіт про якість» | Журнал регресії, матриця простежуваності, звіт про якість | [`docs/sprint5/`](docs/sprint5/) |

Статут команди — [`docs/team/charter.md`](docs/team/charter.md).

## Як запустити автотести

Потрібні JDK 17 і Maven 3.9+; для UI-тестів — Google Chrome. Подробиці — [`code/README.md`](code/README.md).

```bash
cd code
mvn clean test                                  # юніт-тести модуля (зараз v2: 52 запуски, 5 failures — відкриті дефекти)
mvn test -Dgroups=ui -DexcludedGroups=none      # UI-тести demo (5 тестів)
```
