import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CardOrderTest {

    private WebDriver driver;
    private WebDriverWait wait;

    private final By nameField = By.cssSelector("[data-test-id='name']");
    private final By nameInput = By.cssSelector("[data-test-id='name'] input");

    private final By phoneField = By.cssSelector("[data-test-id='phone']");
    private final By phoneInput = By.cssSelector("[data-test-id='phone'] input");

    private final By agreementField = By.cssSelector("[data-test-id='agreement']");
    private final By continueButton = By.cssSelector("button");

    @BeforeAll
    static void setupAll() {
        WebDriverManager.chromedriver().setup();
    }

    @BeforeEach
    void setup() {
        ChromeOptions options = new ChromeOptions();

        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--no-sandbox");
        options.addArguments("--headless=new");
        options.addArguments("--window-size=1920,1080");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // ============================================================
    // ЗАДАЧА №1: ЗАКАЗ КАРТЫ
    // ============================================================

    @Nested
    @DisplayName("Задача №1: успешная отправка формы заказа карты")
    class Task1CardOrder {

        @Test
        @DisplayName("Успешная отправка формы с валидными именем, телефоном и согласием")
        void shouldSendCardOrderFormWithValidData() {
            openApplication();

            String validName = "Иван Петров";
            String validPhone = "+79001234567";

            fillName(validName);
            fillPhone(validPhone);
            acceptAgreement();
            submitForm();

            wait.until(
                    ExpectedConditions.textToBePresentInElementLocated(
                            By.cssSelector("body"),
                            "Ваша заявка успешно отправлена"
                    )
            );
        }
    }

    // ============================================================
    // ЗАДАЧА №2: ПРОВЕРКА ВАЛИДАЦИИ
    // Проверяем не точный текст ошибки, а появление класса input_invalid.
    // ============================================================

    @Nested
    @DisplayName("Задача №2: валидация полей формы заказа карты")
    class Task2Validation {

        @Test
        @DisplayName("Ошибка, имя не заполнено")
        void shouldShowErrorIfNameIsEmpty() {
            openApplication();

            String validPhone = "+79001234567";

            fillPhone(validPhone);
            acceptAgreement();
            submitForm();

            assertFieldIsInvalid(nameField);

            assertFieldIsNotInvalid(phoneField);
            assertFieldIsNotInvalid(agreementField);
        }

        @Test
        @DisplayName("Ошибка, имя заполнено латиницей вместо кириллицы")
        void shouldShowErrorIfNameContainsLatinLetters() {
            openApplication();

            String latinName = "Ivan Petrov";
            String validPhone = "+79001234567";

            fillName(latinName);
            fillPhone(validPhone);
            acceptAgreement();
            submitForm();

            assertFieldIsInvalid(nameField);

            assertFieldIsNotInvalid(phoneField);
            assertFieldIsNotInvalid(agreementField);
        }

        @Test
        @DisplayName("Ошибка, телефон не заполнен")
        void shouldShowErrorIfPhoneIsEmpty() {
            openApplication();

            String validName = "Иван Петров";

            fillName(validName);
            acceptAgreement();
            submitForm();

            assertFieldIsInvalid(phoneField);

            assertFieldIsNotInvalid(nameField);
            assertFieldIsNotInvalid(agreementField);
        }

        @Test
        @DisplayName("Ошибка, телефон без символа '+' в начале")
        void shouldShowErrorIfPhoneDoesNotStartWithPlus() {
            openApplication();

            String validName = "Иван Петров";
            String phoneWithoutPlus = "79001234567";

            fillName(validName);
            fillPhone(phoneWithoutPlus);
            acceptAgreement();
            submitForm();

            assertFieldIsInvalid(phoneField);

            assertFieldIsNotInvalid(nameField);
            assertFieldIsNotInvalid(agreementField);
        }

        @Test
        @DisplayName("Ошибка, телефон неправильной длины")
        void shouldShowErrorIfPhoneIsTooShort() {
            openApplication();

            String validName = "Иван Петров";
            String shortPhone = "+7900123456";

            fillName(validName);
            fillPhone(shortPhone);
            acceptAgreement();
            submitForm();

            assertFieldIsInvalid(phoneField);

            assertFieldIsNotInvalid(nameField);
            assertFieldIsNotInvalid(agreementField);
        }

        @Test
        @DisplayName("Ошибка, чекбокс согласия не отмечен")
        void shouldShowErrorIfAgreementIsNotChecked() {
            openApplication();

            String validName = "Иван Петров";
            String validPhone = "+79001234567";

            fillName(validName);
            fillPhone(validPhone);
            submitForm();

            assertFieldIsInvalid(agreementField);

            assertFieldIsNotInvalid(nameField);
            assertFieldIsNotInvalid(phoneField);
        }

        @Test
        @DisplayName("При нескольких ошибках подсвечивается только первое невалидное поле")
        void shouldHighlightOnlyFirstInvalidFieldIfAllFieldsAreEmpty() {
            openApplication();

            submitForm();

            assertFieldIsInvalid(nameField);

            assertFieldIsNotInvalid(phoneField);
            assertFieldIsNotInvalid(agreementField);
        }

        @Test
        @DisplayName("Ошибка, имя содержит цифры")
        void shouldShowErrorIfNameContainsDigits() {
            openApplication();

            String nameWithDigits = "Иван123 Петров";
            String validPhone = "+79001234567";

            fillName(nameWithDigits);
            fillPhone(validPhone);
            acceptAgreement();
            submitForm();

            assertFieldIsInvalid(nameField);

            assertFieldIsNotInvalid(phoneField);
            assertFieldIsNotInvalid(agreementField);
        }

        @Test
        @DisplayName("Ошибка, имя содержит спецсимволы")
        void shouldShowErrorIfNameContainsSpecialSymbols() {
            openApplication();

            String nameWithSpecialSymbols = "Иван @Петров";
            String validPhone = "+79001234567";

            fillName(nameWithSpecialSymbols);
            fillPhone(validPhone);
            acceptAgreement();
            submitForm();

            assertFieldIsInvalid(nameField);

            assertFieldIsNotInvalid(phoneField);
            assertFieldIsNotInvalid(agreementField);
        }

        @Test
        @DisplayName("Ошибка, имя состоит только из пробелов")
        void shouldShowErrorIfNameContainsExtraSpaces() {
            openApplication();

            String nameWithExtraSpaces = "   ";
            String validPhone = "+79001234567";

            fillName(nameWithExtraSpaces);
            fillPhone(validPhone);
            acceptAgreement();
            submitForm();

            assertFieldIsInvalid(nameField);

            assertFieldIsNotInvalid(phoneField);
            assertFieldIsNotInvalid(agreementField);
        }

        @Test
        @DisplayName("Ошибка, имя содержит смешанный алфавит")
        void shouldShowErrorIfNameContainsMixedAlphabet() {
            openApplication();

            String mixedName = "Иван Petrov";
            String validPhone = "+79001234567";

            fillName(mixedName);
            fillPhone(validPhone);
            acceptAgreement();
            submitForm();

            assertFieldIsInvalid(nameField);

            assertFieldIsNotInvalid(phoneField);
            assertFieldIsNotInvalid(agreementField);
        }

        @Test
        @DisplayName("Ошибка, телефон состоит только из пробелов")
        void shouldShowErrorIfPhoneContainsOnlySpaces() {
            openApplication();

            String validName = "Иван Петров";
            String phoneWithSpaces = "   ";

            fillName(validName);
            fillPhone(phoneWithSpaces);
            acceptAgreement();
            submitForm();

            assertFieldIsInvalid(phoneField);

            assertFieldIsNotInvalid(nameField);
            assertFieldIsNotInvalid(agreementField);
        }

        @Test
        @DisplayName("Ошибка, телефон содержит буквы")
        void shouldShowErrorIfPhoneContainsLetters() {
            openApplication();

            String validName = "Иван Петров";
            String phoneWithLetters = "+7900ABC4567";

            fillName(validName);
            fillPhone(phoneWithLetters);
            acceptAgreement();
            submitForm();

            assertFieldIsInvalid(phoneField);

            assertFieldIsNotInvalid(nameField);
            assertFieldIsNotInvalid(agreementField);
        }

        @Test
        @DisplayName("Ошибка, телефон содержит скобки и дефисы")
        void shouldShowErrorIfPhoneContainsFormattingSymbols() {
            openApplication();

            String validName = "Иван Петров";
            String phoneWithFormatting = "+7(900)123-45-67";

            fillName(validName);
            fillPhone(phoneWithFormatting);
            acceptAgreement();
            submitForm();

            assertFieldIsInvalid(phoneField);

            assertFieldIsNotInvalid(nameField);
            assertFieldIsNotInvalid(agreementField);
        }

        @Test
        @DisplayName("Ошибка, телефон начинается с двух плюсов")
        void shouldShowErrorIfPhoneStartsWithTwoPluses() {
            openApplication();

            String validName = "Иван Петров";
            String phoneWithTwoPluses = "++79001234567";

            fillName(validName);
            fillPhone(phoneWithTwoPluses);
            acceptAgreement();
            submitForm();

            assertFieldIsInvalid(phoneField);

            assertFieldIsNotInvalid(nameField);
            assertFieldIsNotInvalid(agreementField);
        }

        @Test
        @DisplayName("Ошибка, телефон слишком длинный")
        void shouldShowErrorIfPhoneIsTooLong() {
            openApplication();

            String validName = "Иван Петров";
            String longPhone = "+790012345678";

            fillName(validName);
            fillPhone(longPhone);
            acceptAgreement();
            submitForm();

            assertFieldIsInvalid(phoneField);

            assertFieldIsNotInvalid(nameField);
            assertFieldIsNotInvalid(agreementField);
        }

        @Test
        @DisplayName("Ошибка, телефон содержит только плюс")
        void shouldShowErrorIfPhoneContainsOnlyPlus() {
            openApplication();

            String validName = "Иван Петров";
            String plusOnlyPhone = "+";

            fillName(validName);
            fillPhone(plusOnlyPhone);
            acceptAgreement();
            submitForm();

            assertFieldIsInvalid(phoneField);

            assertFieldIsNotInvalid(nameField);
            assertFieldIsNotInvalid(agreementField);
        }

        @Test
        @DisplayName("При ошибках телефона и согласия первым подсвечивается телефон")
        void shouldHighlightPhoneFieldFirstIfPhoneAndAgreementAreInvalid() {
            openApplication();

            String validName = "Иван Петров";

            fillName(validName);
            submitForm();

            assertFieldIsInvalid(phoneField);

            assertFieldIsNotInvalid(nameField);
            assertFieldIsNotInvalid(agreementField);
        }
    }

    // ============================================================
    // ОБЩИЕ МЕТОДЫ ДЛЯ ЗАДАЧИ №1 И ЗАДАЧИ №2
    // ============================================================

    private void openApplication() {
        driver.get("http://localhost:9999");

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(nameInput)
        );
    }

    private void fillName(String value) {
        driver.findElement(nameInput).sendKeys(value);
    }

    private void fillPhone(String value) {
        driver.findElement(phoneInput).sendKeys(value);
    }

    private void acceptAgreement() {
        driver.findElement(agreementField).click();
    }

    private void submitForm() {
        driver.findElement(continueButton).click();
    }

    private void assertFieldIsInvalid(By fieldSelector) {
        wait.until(driver -> {
            WebElement field = driver.findElement(fieldSelector);
            String classAttribute = field.getAttribute("class");

            return classAttribute != null
                    && classAttribute.contains("input_invalid");
        });

        WebElement field = driver.findElement(fieldSelector);
        String classAttribute = field.getAttribute("class");

        assertTrue(
                classAttribute != null && classAttribute.contains("input_invalid"),
                "Поле должно получить класс input_invalid"
        );
    }

    private void assertFieldIsNotInvalid(By fieldSelector) {
        WebElement field = driver.findElement(fieldSelector);
        String classAttribute = field.getAttribute("class");

        assertFalse(
                classAttribute != null && classAttribute.contains("input_invalid"),
                "Поле не должно иметь класс input_invalid"
        );
    }
}
