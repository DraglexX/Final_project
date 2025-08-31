package utils;

import static com.codeborne.selenide.Selenide.executeJavaScript;

public class UiSession {
    public static void applyLocalStorageAuth(String token, Object userObj){
        if (token == null || token.isBlank()) return;
        executeJavaScript("window.localStorage.setItem('islogin','true');");
        executeJavaScript("window.localStorage.setItem('token', arguments[0]);", token);
        if (userObj != null) {
            executeJavaScript(
                    "window.localStorage.setItem('user', JSON.stringify(arguments[0]));",
                    userObj
            );
        }
    }
}