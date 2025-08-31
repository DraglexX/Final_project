package utils;

import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import com.codeborne.selenide.WebDriverRunner;

public class Attach {
    public static void screenshot(String name){
        byte[] shot = ((TakesScreenshot) WebDriverRunner.getWebDriver()).getScreenshotAs(OutputType.BYTES);
        Allure.getLifecycle().addAttachment(name, "image/png", "png", shot);
    }
}
