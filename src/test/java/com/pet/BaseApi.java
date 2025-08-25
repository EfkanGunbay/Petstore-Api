package com.pet;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public class BaseApi {
    public static final String BASE_URL = System.getProperty("BASE_URL", System.getenv().getOrDefault("BASE_URL", "https://petstore.swagger.io/v2"));
    public static final long SLA_MS = Long.parseLong(System.getProperty("SLA_MS", System.getenv().getOrDefault("SLA_MS", "2500")));
    public static final String SLACK_WEBHOOK_URL = System.getProperty("SLACK_WEBHOOK_URL", System.getenv().getOrDefault("SLACK_WEBHOOK_URL", ""));
    public static final String TEAMS_WEBHOOK_URL = System.getProperty("TEAMS_WEBHOOK_URL", System.getenv().getOrDefault("TEAMS_WEBHOOK_URL", ""));

    public static RequestSpecification spec() {
        return new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .log(LogDetail.URI)
                .log(LogDetail.BODY)
                .build();
    }

    public static RequestSpecification givenSpec() {
        return given().spec(spec());
    }
}
