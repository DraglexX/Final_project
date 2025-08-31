package hooks;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.qameta.allure.selenide.AllureSelenide;
import utils.ScenarioContext;
import data.TestUserManager;
import config.TestConfig;
import utils.Attach;
import utils.UiSession;

import static com.codeborne.selenide.Selenide.*;

public class CucumberHooks {
    private final ScenarioContext ctx;
    private final TestUserManager userManager;

    public CucumberHooks(ScenarioContext ctx, TestUserManager userManager){
        this.ctx = ctx;
        this.userManager = userManager;
    }

    @Before
    public void setUp(io.cucumber.java.Scenario scenario) {
        SelenideLogger.addListener("allure", new AllureSelenide());
        TestConfig.init();

        open(Configuration.baseUrl);


        try {
            clearBrowserCookies();                 // <— Новое
            clearBrowserLocalStorage();            // <— Новое
            executeJavaScript("window.sessionStorage.clear();"); // <— Новое
        } catch (Throwable ignore) { }
        refresh();

        boolean isAuth = scenario.getSourceTagNames().contains("@auth");
        boolean isRegistration = scenario.getSourceTagNames().contains("@reg");


        if (isAuth || isRegistration) {
            try {
                if ($x("//*[normalize-space()='Выйти']").exists()) {
                    $x("//*[normalize-space()='Выйти']").click();

                    clearBrowserCookies();
                    clearBrowserLocalStorage();
                    executeJavaScript("window.sessionStorage.clear();");
                    refresh();
                }
            } catch (Throwable ignore) { }
        }

        if (TestConfig.setupViaApi()) {

            userManager.ensureFreshUser();


            if (!(isAuth || isRegistration)) {
                String token = ctx.get("token");
                Object user = ctx.get("user");
                UiSession.applyLocalStorageAuth(token, user);
                refresh();
            }
        }
    }


    @After
    public void tearDown(Scenario scenario){
        if (scenario.isFailed()) {
            try { Attach.screenshot("failure"); } catch (Throwable ignore) {}
        }

        try {
            clearBrowserCookies();
            clearBrowserLocalStorage();
            executeJavaScript("window.sessionStorage.clear();");
        } catch (Throwable ignore) { }
    }
}