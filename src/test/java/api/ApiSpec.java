package api;

import config.TestConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public class ApiSpec {
    private static RequestSpecification spec;

    public static RequestSpecification spec() {
        if (spec == null) {
            spec = new RequestSpecBuilder()
                    .setBaseUri(TestConfig.apiBaseUrl())
                    .setBasePath("/api")
                    .setContentType(ContentType.JSON)
                    .log(LogDetail.URI).log(LogDetail.METHOD).log(LogDetail.BODY)
                    .build();
        }
        return spec;
    }
}
