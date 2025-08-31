package steps;

import io.cucumber.java.en.Given;
import pages.BasePage;

public class CommonSteps {
    private final BasePage basePage;
    public CommonSteps(BasePage basePage){ this.basePage = basePage; }

    @Given("мы открываем главную страницу")
    public void openRoot(){ basePage.openRoot(); }
}