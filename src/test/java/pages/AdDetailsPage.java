package pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.Condition.*;

public class AdDetailsPage extends BasePage {
    private final SelenideElement deleteBtn = $("[data-testid='delete-ad']");
    private final SelenideElement confirmBtn = $("button[data-testid='confirm']");

    public void shouldHaveTitle(String title){
        $("h1").shouldHave(text(title));
    }

    public void deleteAndConfirm(){
        deleteBtn.shouldBe(visible).click();
        confirmBtn.click();
    }
}
