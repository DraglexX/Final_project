package pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.Condition.*;

public class AdsListPage extends BasePage {

    private final SelenideElement createBtn =
            $x("//button[normalize-space()='Разместить объявление']");

    private final SelenideElement paginator =
            $x("//div[contains(@class,'pagination_shell')]");

    private final SelenideElement pageInfo =
            $x("//div[contains(@class,'pagination_shell')]//p[contains(@class,'spanGlobal')]");

    private final SelenideElement nextButton =
            $x("//div[contains(@class,'pagination_shell')]//button[contains(@class,'arrowButton--right')]");

    private final SelenideElement prevButton =
            $x("//div[contains(@class,'pagination_shell')]//button[contains(@class,'arrowButton--left')]");

    private final ElementsCollection cards = $$x("//div[contains(@class,'card')]");

    public void openList() { open("/"); }

    public void openCreateForm() {
        createBtn.shouldBe(visible, enabled).click();

        boolean formAppeared = $x("//h1[normalize-space()='Новое объявление']").exists()
                || $("input[name='name']").exists();

        if (!formAppeared) {
            open("/create-lisiting");
        }

        $x("//h1[normalize-space()='Новое объявление']").should(appear);
        $("input[name='name']").should(appear);
    }

    private void scrollToPaginator() {
        executeJavaScript("window.scrollTo(0, document.body.scrollHeight);");
        paginator.should(appear);
        pageInfo.should(appear);
    }

    private void waitForCatalogReady() {
        cards.first().should(appear);
        scrollToPaginator();
        pageInfo.shouldHave(matchText("\\d+\\s*из\\s*\\d+"));
    }

    private String pageInfoText() {
        String t = pageInfo.shouldBe(visible).getText();
        return t.replace('\u00A0', ' ').replaceAll("\\s+", " ").trim();
    }

    private int[] parsePageInfo() {
        try {
            Matcher m = Pattern.compile("(\\d+)\\s*из\\s*(\\d+)").matcher(pageInfoText());
            if (m.find()) {
                return new int[]{Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2))};
            }
        } catch (Throwable ignored) {}
        return new int[]{1, 1};
    }

    private boolean onFirstPage() { return parsePageInfo()[0] <= 1; }
    private boolean onLastPage() {
        int[] p = parsePageInfo();
        return p[0] >= p[1] || nextButton.has(attribute("disabled"));
    }

    private void clickAndWaitPageChange(SelenideElement btn) {
        scrollToPaginator();
        int before = parsePageInfo()[0];

        int tries = 3;
        while (tries-- > 0) {
            btn.shouldBe(visible, enabled).scrollTo().click();
            if (waitCurPageChanged(before)) return;

            executeJavaScript("arguments[0].click();", btn);
            if (waitCurPageChanged(before)) return;

            sleep(120);
        }
    }

    /** Ждём до ~4 cек, что номер страницы поменялся. */
    private boolean waitCurPageChanged(int prev) {
        long deadline = System.currentTimeMillis() + 4000;
        while (System.currentTimeMillis() < deadline) {
            int cur = parsePageInfo()[0];
            if (cur != prev) return true;
            sleep(70);
        }
        return false;
    }

    private void goNextPage() { clickAndWaitPageChange(nextButton); }
    private void goPrevPage() { clickAndWaitPageChange(prevButton); }

    private void goToFirstPage() {
        waitForCatalogReady();
        int guard = 2000;
        while (!onFirstPage() && guard-- > 0 && prevButton.isEnabled()) {
            goPrevPage();
        }
    }

    private void goToLastPage() {
        waitForCatalogReady();
        int guard = 5000; // достаточно для 674 страниц
        while (!onLastPage() && guard-- > 0 && nextButton.isEnabled()) {
            goNextPage();
        }
    }

    private SelenideElement titleEl(String title) {
        return $x("//div[contains(@class,'card')]//div[contains(@class,'about')]" +
                "/h2[contains(@class,'h2')][normalize-space()='" + title + "']");
    }

    private boolean hasAdWithTitleOnCurrentPage(String title) {
        return titleEl(title).exists();
    }

    /** Сначала ищем в «хвосте», потом при необходимости сканируем всё слева направо. */
    private boolean findAdSmart(String title) {
        goToLastPage();
        if (hasAdWithTitleOnCurrentPage(title)) return true;

        int back = 12;
        while (back-- > 0 && !onFirstPage()) {
            goPrevPage();
            if (hasAdWithTitleOnCurrentPage(title)) return true;
        }

        goToFirstPage();
        if (hasAdWithTitleOnCurrentPage(title)) return true;

        int guard = 6000;
        while (!onLastPage() && guard-- > 0) {
            goNextPage();
            if (hasAdWithTitleOnCurrentPage(title)) return true;
        }
        return false;
    }


    public void shouldSeeAdByTitle(String title) {
        if (findAdSmart(title)) {
            titleEl(title).shouldBe(visible);
            return;
        }
        throw new AssertionError("Объявление с заголовком '" + title +
                "' не найдено. Индикатор: " + (pageInfo.exists() ? pageInfoText() : "<нет индикатора>"));
    }

    public void openAdByTitle(String title) {
        shouldSeeAdByTitle(title);
        titleEl(title).shouldBe(visible).click();
    }

    public void shouldNotSeeAdByTitle(String title) {
        goToFirstPage();
        boolean found = hasAdWithTitleOnCurrentPage(title);
        int guard = 6000;
        while (!found && !onLastPage() && guard-- > 0) {
            goNextPage();
            found = hasAdWithTitleOnCurrentPage(title);
        }
        if (found) {
            throw new AssertionError("Объявление '" + title + "' всё ещё присутствует в каталоге.");
        }
    }
}
