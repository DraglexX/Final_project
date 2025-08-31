package pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.Condition.*;

public class AdFormPage extends BasePage {

    private final SelenideElement titleInput = $("input[name='name']");
    private final SelenideElement descInput  = $("textarea[name='description']");
    private final SelenideElement priceInput = $("input[name='price']");
    private final SelenideElement saveBtn    = $("button[type='submit']");


    private final SelenideElement categoryInput = $("input[name='category']");


    public void fillAndSave(String category, String title, String description, String price) {

        titleInput.shouldBe(visible).setValue(title);
        selectCategoryIfNeeded(category);
        descInput.shouldBe(visible).setValue(description);
        priceInput.shouldBe(visible).setValue(price);
        saveBtn.shouldBe(enabled).click();

        $x("//h1[normalize-space()='Новое объявление']").shouldNot(exist);
    }

    private void selectCategoryIfNeeded(String category) {
        if (category == null || category.isBlank()) return;

        String current = categoryInput.getValue();
        if (current != null && category.equalsIgnoreCase(current)) return;

        SelenideElement container =
                categoryInput.$x("./ancestor::div[contains(@class,'dropDownMenu_dropMenu')]");

        SelenideElement arrow = container.$x(".//button[contains(@class,'dropDownMenu_arrow')]")
                .shouldBe(visible, enabled);

        arrow.scrollTo().click();


        SelenideElement menu = findMenuInside(container);
        if (!menu.exists()) {
            categoryInput.click();
            menu = findMenuInside(container);
        }

        if (!menu.exists()) {
            menu = findMenuGlobally();
        }

        menu.should(appear);


        SelenideElement option = menu.$x(".//button[.//span[normalize-space()='" + category + "']]");
        if (!option.exists()) {
            option = menu.$x(".//*[self::button or self::div]//span[normalize-space()='" + category + "']/ancestor::button[1]");
        }
        option.shouldBe(visible, enabled).click();

        categoryInput.shouldHave(value(category));
    }

    private SelenideElement findMenuInside(SelenideElement container) {
        SelenideElement m = container.$x(".//div[contains(@class,'dropDownMenu_options')]");
        if (!m.exists()) {
            m = container.$x(".//div[contains(@class,'dropDownMenu_hidden')]");
        }
        return m;
    }

    private SelenideElement findMenuGlobally() {
        SelenideElement m = $x("//div[contains(@class,'dropDownMenu_options') and not(contains(@style,'display: none'))]");
        if (!m.exists()) {
            m = $x("//div[contains(@class,'dropDownMenu_hidden') and not(contains(@style,'display: none'))]");
        }
        return m;
    }
}
