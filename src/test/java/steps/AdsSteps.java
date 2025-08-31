package steps;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.AdDetailsPage;
import pages.AdFormPage;
import pages.AdsListPage;
import pages.ProfilePage;
import utils.ScenarioContext;
import data.DataFactory;

public class AdsSteps {
    private final AdsListPage listPage;
    private final AdFormPage formPage;
    private final AdDetailsPage detailsPage;
    private final ProfilePage profilePage;
    private final ScenarioContext ctx;

    public AdsSteps(AdsListPage listPage, AdFormPage formPage, AdDetailsPage detailsPage, ProfilePage profilePage, ScenarioContext ctx){
        this.listPage = listPage;
        this.formPage = formPage;
        this.detailsPage = detailsPage;
        this.profilePage = profilePage;
        this.ctx = ctx;
    }

    @And("мы открываем форму создания объявления")
    public void openCreate(){
        listPage.openList();
        listPage.openCreateForm();
    }

    @When("мы создаём корректное объявление")
    public void createAd(){
        String title = DataFactory.adTitle();
        ctx.put("adTitle", title);
        formPage.fillAndSave(DataFactory.category(), title, DataFactory.adDescription(), DataFactory.adPrice());
    }

    @Then("объявление появляется в списке и деталях")
    public void assertCreated(){
        listPage.openList();
        listPage.shouldSeeAdByTitle(ctx.get("adTitle"));
        listPage.openAdByTitle(ctx.get("adTitle"));
        detailsPage.shouldHaveTitle(ctx.get("adTitle"));
    }

    @When("мы редактируем объявление и меняем заголовок")
    public void editAd(){
        String newTitle = DataFactory.adTitle();
        ctx.put("adTitle", newTitle);
        profilePage.openEditForAd(ctx.get("adTitle"));
        formPage.fillAndSave(DataFactory.category(), newTitle, DataFactory.adDescription(), DataFactory.adPrice());
    }

    @Then("в деталях виден обновленный заголовок")
    public void assertEdited(){
        listPage.openList();
        listPage.shouldSeeAdByTitle(ctx.get("adTitle"));
        listPage.openAdByTitle(ctx.get("adTitle"));
        detailsPage.shouldHaveTitle(ctx.get("adTitle"));
    }

    @When("мы удаляем объявление")
    public void deleteAd(){
        // В системе удаления сейчас нет — шаг оставлен для будущей реализации.
        throw new UnsupportedOperationException("Удаление объявления недоступно в текущей версии фронта/бэка.");
    }

    @Then("объявление отсутствует в списке")
    public void assertDeleted(){
        // Оставлено для будущей реализации
    }
}
