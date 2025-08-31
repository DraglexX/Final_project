package pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.Condition.*;

public class ProfilePage extends BasePage {

    private final SelenideElement headerProfileBtn = $("button.circleSmall");

    public void openFromHeader() {
        headerProfileBtn.shouldBe(visible, enabled).click();
        $x("//h1[normalize-space()='Мои объявления']").should(appear);
    }

    /** Открыть редактирование конкретного объявления по заголовку */
    public void openEditForAd(String title) {
        openFromHeader();
        SelenideElement card = $x("//div[contains(@class,'profilePage_listningBlock')]//div[contains(@class,'card')]//h2[normalize-space()='" + title + "']/ancestor::div[contains(@class,'card')]");
        card.shouldBe(visible);
        card.$("button.editButton").shouldBe(visible, enabled).click();
        $("input[name='name']").should(appear);
    }
}
