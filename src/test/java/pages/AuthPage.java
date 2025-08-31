package pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.Condition.*;

public class AuthPage extends BasePage {

    private final SelenideElement headerLoginBtn =
            $x("//button[normalize-space()='Вход и регистрация']");

    private SelenideElement modalContainer() {
        return $x("//div[contains(@class,'homePage_modal')]");
    }
    private SelenideElement modalForm() {
        return $x("//form[contains(@class,'popUp_shell')]");
    }

    private SelenideElement modalTitle() {
        return modalForm().$("h1.h1");
    }

    private SelenideElement emailInput() { return modalForm().$("input[name='email']"); }
    private SelenideElement passwordInput() { return modalForm().$("input[name='password']"); }
    private SelenideElement submitPasswordInput() { return modalForm().$("input[name='submitPassword']"); }

    private SelenideElement loginSubmitBtn() {
        return modalForm().$x(".//button[@type='submit' and normalize-space()='Войти']");
    }
    private SelenideElement registerSubmitBtn() {
        return modalForm().$x(".//button[@type='submit' and normalize-space()='Создать аккаунт']");
    }
    private SelenideElement linkNoAccountBtn() {
        return $x("//button[contains(normalize-space(.),'Нет аккаунта')]");
    }

    private SelenideElement linkAlreadyHasAccountBtn() {
        return modalForm().$x(".//button[normalize-space()='Уже есть аккаунт']");
    }


    public void openLogin(){

        if ($x("//*[normalize-space()='Выйти']").exists()) return;

        if ($x("//form[contains(@class,'popUp_shell')]//h1[contains(@class,'h1')][normalize-space()='Войти']").exists()) return;

        headerLoginBtn.shouldBe(visible).click();

        modalForm().should(appear);
        modalTitle().shouldHave(text("Войти"));
    }


    public void openRegister(){
        if ($x("//form[contains(@class,'popUp_shell')]//h1[contains(@class,'h1')][normalize-space()='Зарегистрироваться']").exists()) return;

        openLogin(); // гарантированно открываем модалку

        modalForm().should(appear);

        linkNoAccountBtn().scrollTo().shouldBe(visible, enabled).click();

        modalForm().should(appear);
        modalTitle().shouldHave(text("Зарегистрироваться"));
        submitPasswordInput().shouldBe(visible);
    }


    public void login(String email, String password){
        openLogin();
        emailInput().shouldBe(visible).setValue(email);
        passwordInput().setValue(password);
        loginSubmitBtn().click();
    }

    public void register(String email, String password){
        openRegister();
        emailInput().shouldBe(visible).setValue(email);
        passwordInput().setValue(password);
        submitPasswordInput().shouldBe(visible).setValue(password);
        registerSubmitBtn().click();
    }

    public void shouldBeLoggedIn() {
        $x("//*[normalize-space()='Выйти']").should(appear);
    }

    public void logoutIfLoggedIn() {
        if ($x("//*[normalize-space()='Выйти']").exists()) {
            $x("//*[normalize-space()='Выйти']").click();
            $x("//button[normalize-space()='Вход и регистрация']").should(appear);
        }
    }

    public void shouldSeeDuplicateEmailError() {

        SelenideElement form = $x("//form[contains(@class,'popUp_shell')]").should(appear);

        if (form.$x(".//*[contains(normalize-space(.),'Почта уже используется')]").exists()) {
            form.$x(".//*[contains(normalize-space(.),'Почта уже используется')]").should(appear);
            return;
        }


        form.$x(".//*[normalize-space(.)='Ошибка']").should(appear);
    }

}