# UI-сценарії WebDriver

**Demo:** https://buggy.justtestit.org · **Клас-основа:** `ui/BaseUiTest` (новий Chrome на кожен тест, headless; `-Dheaded=true` — з вікном) · **Обліковий запис:** `mma-main` (параметри `-Dautorate.login`, `-Dautorate.password`).

Сценарії обрано зі спринта 3 за правилом «спершу ті, що пройшли, з високим пріоритетом»: вхід (позитивний і негативний), форма реєстрації з валідацією, головна таблиця продукту. Кейси, що впали (TC-015, TC-017, TC-019…), не автоматизовано: їхні дефекти стабільно відтворюються вручну і перевірятимуться в регресії спринта 5.

| TC (спринт 3) | Тест-метод | Кроки | Локатори | Очікування (явні) | Перевірки |
|---|---|---|---|---|---|
| TC-010 (F-40) | `LoginTest#successfulLoginOnMakePage` | Головна → перша марка → вхід → вихід | `a[href*='/make/']`; `name=login`, `name=password`; кнопка `//button[normalize-space()='Login']`; `linkText=Logout`, `linkText=Profile` | `urlContains("/make/")`; `visibilityOf(Logout)`; після виходу `visibilityOf(name=login)` | м'які (`assertAll`): URL лишився `/make/`, є «Profile», поля логіна немає; жорстка: поле логіна повернулося |
| TC-011 (F-40, GUI-30) | `LoginTest#wrongPasswordShowsMessage` | Невірний пароль → повідомлення → правильний пароль | те саме + `//*[normalize-space()='Invalid username/password']` | `visibilityOf(повідомлення)`; `visibilityOf(Logout)` | м'які: текст «Invalid username/password», «Logout» відсутній; жорстка: повідомлення зникло після входу |
| TC-008 (GUI-20) | `RegistrationTest#registerDisabledWhilePasswordsDiffer` | /register → паролі різні → виправити | `id=username`, `firstName`, `lastName`, `password`, `confirmPassword`; `//button[normalize-space()='Register']`; `//*[normalize-space()='Passwords do not match']` | `visibilityOf(повідомлення)`; `elementToBeClickable(Register)` | м'які: повідомлення видно, кнопка неактивна; жорстка: кнопка активна після виправлення |
| TC-005 (F-30) | `RegistrationTest#passwordWithoutSymbolRejected` | /register → пароль `Test1222` → Register | ті самі поля; `//*[contains(text(),'did not conform')]` | `elementToBeClickable(Register)`; `visibilityOf(помилка)` | жорстка: текст помилки містить «symbol». Обліковий запис не створюється |
| TC-014 (F-70) | `OverallRatingTest#overallTableColumnsAndRankOrder` | /overall → заголовки → ранги | `table thead th`, `table tbody tr`, `td` | `numberOfElementsToBeMoreThan(rows, 0)` | м'які: 6 заголовків F-70; жорстка: ранг зростає зверху вниз |

Локатори перевірено за розміткою demo в DevTools (Ctrl+F у вкладці Elements). Якщо demo оновиться й тест упаде з `TimeoutException`/`NoSuchElementException`, спершу звірте локатор — це не дефект продукту.

## Selenium IDE

Файл `code/selenium-ide/autorate.side` — 2 сценарії (набір «Sprint 4»): TC-011 і TC-008, з командами `waitForElementVisible`, `assertText`, `verifyElementNotPresent`, `verifyElementPresent`. Експорт у Java JUnit — `code/selenium-ide/export/`; адаптовані до JUnit 5 версії тих самих сценаріїв — `LoginTest#wrongPasswordShowsMessage` і `RegistrationTest#registerDisabledWhilePasswordsDiffer`.

Примітка: Selenium IDE для Chrome більше не встановлюється (Chrome Web Store, відмова від Manifest V2), тому використано розширення Selenium IDE 3.17 для Firefox. Команда `type` у ньому падає в сучасному Firefox з помилкою `n.createEvent(...).initKeyEvent is not a function`; введення тексту замінено командою `executeScript`, яка задає значення поля і генерує подію `input` (без неї Angular не бачить зміни).
