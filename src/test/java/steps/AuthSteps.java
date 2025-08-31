package steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.AuthPage;
import utils.ScenarioContext;
import config.TestConfig;
import data.DataFactory;

import static com.codeborne.selenide.Selenide.$x;

public class AuthSteps {
    private final AuthPage authPage;
    private final ScenarioContext ctx;
    public AuthSteps(AuthPage authPage, ScenarioContext ctx){
        this.authPage = authPage; this.ctx = ctx;
    }

    @Given("существует пользователь, созданный через API")
    public void userExists(){  }

    @When("мы логинимся через UI с его email и паролем")
    public void loginUi(){
        if ($x("//*[normalize-space()='Выйти']").exists()) return;

        String email = ctx.get("email");
        String password = ctx.get("password");
        if (email == null || password == null) {
            email = TestConfig.testUserEmail();
            password = TestConfig.testUserPassword();
        }
        authPage.login(email, password);
    }

    @Then("видим, что вошли в систему")
    public void assertLogged(){ authPage.shouldBeLoggedIn(); }

    @Given("мы на странице регистрации")
    public void onRegister(){ authPage.openRegister(); }

    @When("мы регистрируемся с уникальными данными")
    public void doRegister(){
        String email = DataFactory.uniqueEmail();
        String password = DataFactory.password();

        ctx.put("email", email);
        ctx.put("password", password);
        ctx.put("name", DataFactory.name());

        authPage.register(email, password);
    }


    @When("выходим из аккаунта")
    public void logout(){
        authPage.logoutIfLoggedIn();
    }

    @When("пытаемся зарегистрироваться с тем же email")
    public void registerWithSameEmail(){
        String email = ctx.get("email");
        String password = ctx.get("password");
        authPage.register(email, password);
    }

    @Then("видим сообщение об ошибке о существующем email")
    public void assertDuplicateEmailError(){
        authPage.shouldSeeDuplicateEmailError();
    }
}
