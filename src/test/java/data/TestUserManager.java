package data;

import api.AuthApi;
import utils.ScenarioContext;

public class TestUserManager {
    private final ScenarioContext ctx;
    private final AuthApi authApi;

    public TestUserManager(ScenarioContext ctx, AuthApi authApi){
        this.ctx = ctx;
        this.authApi = authApi;
    }

    public void ensureFreshUser(){
        String email = DataFactory.uniqueEmail();
        String password = DataFactory.password();
        String name = DataFactory.name();

        AuthApi.AuthResult r = authApi.signup(email, password, name);

        ctx.put("email", r.email);
        ctx.put("password", password);
        ctx.put("name", r.name);
        ctx.put("token", r.token);
        ctx.put("user", r.user);
    }
}
