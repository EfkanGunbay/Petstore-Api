package com.pet;

import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Epic("Petstore API")
@Feature("Pet CRUD")
public class PetCrudTests {
    static final ObjectMapper M = new ObjectMapper();
    static Long petId;
    static String schemaJson;

    @AfterAll
    static void notifyChannels() {
        String msg = "Petstore API JUnit run finished. See Allure report for details.";
        SlackNotifier.send(BaseApi.SLACK_WEBHOOK_URL, msg);
        TeamsNotifier.send(BaseApi.TEAMS_WEBHOOK_URL, msg);
    }

    @Test @Order(1) @Story("Create pet")
    void createPet() throws Exception {
        ObjectNode pet = M.createObjectNode();
        pet.put("id", System.currentTimeMillis());
        pet.put("name", "fluffy");
        pet.put("status", "available");
        pet.putArray("photoUrls").add("https://example.com/pet.png");
        petId = pet.get("id").asLong();

        long start = System.currentTimeMillis();
        Response r = BaseApi.givenSpec().body(pet.toString()).when().post("/pet");
        long elapsed = System.currentTimeMillis() - start;

        Allure.addAttachment("Create response", r.asString());
        assertThat(r.statusCode(), anyOf(is(200), is(201)));
        assertThat((double) elapsed, lessThanOrEqualTo((double) BaseApi.SLA_MS));

        schemaJson = SimpleSchemaGenerator.generate(M.readTree(r.asString())).toString();
        Files.createDirectories(Path.of("target/schemas"));
        Files.writeString(Path.of("target/schemas/pet.auto.schema.json"), schemaJson);
    }

    @Test @Order(2) @Story("Get pet")
    void getPet() {
        long start = System.currentTimeMillis();
        Response r = BaseApi.givenSpec().when().get("/pet/{id}", petId);
        long elapsed = System.currentTimeMillis() - start;

        Allure.addAttachment("Get response", r.asString());
        assertThat(r.statusCode(), is(200));
        assertThat((double) elapsed, lessThanOrEqualTo((double) BaseApi.SLA_MS));

        SchemaValidator.validate(schemaJson, r.asString());
    }

    @Test @Order(3) @Story("Update pet")
    void updatePet() throws Exception {
        ObjectNode pet = M.createObjectNode();
        pet.put("id", petId);
        pet.put("name", "fluffy-upd");
        pet.put("status", "sold");
        pet.putArray("photoUrls").add("https://example.com/pet2.png");

        long start = System.currentTimeMillis();
        Response r = BaseApi.givenSpec().body(pet.toString()).when().put("/pet");
        long elapsed = System.currentTimeMillis() - start;

        Allure.addAttachment("Update response", r.asString());
        assertThat(r.statusCode(), anyOf(is(200), is(201)));
        assertThat((double) elapsed, lessThanOrEqualTo((double) BaseApi.SLA_MS));

        SchemaValidator.validate(schemaJson, r.asString());
    }

    @Test @Order(4) @Story("Find by status")
    void findByStatus() {
        long start = System.currentTimeMillis();
        Response r = BaseApi.givenSpec().queryParam("status", "sold").when().get("/pet/findByStatus");
        long elapsed = System.currentTimeMillis() - start;

        Allure.addAttachment("Find response (truncated)", r.asString().substring(0, Math.min(2000, r.asString().length())));
        assertThat(r.statusCode(), is(200));
        assertThat((double) elapsed, lessThanOrEqualTo((double) BaseApi.SLA_MS));
        assertThat(r.asString(), containsString(String.valueOf(petId)));
    }

    @Test @Order(5) @Story("Delete pet")
    void deletePet() {
        long start = System.currentTimeMillis();
        Response d = BaseApi.givenSpec().when().delete("/pet/{id}", petId);
        long elapsed = System.currentTimeMillis() - start;

        Allure.addAttachment("Delete response", d.asString());
        assertThat(d.statusCode(), anyOf(is(200), is(204)));
        assertThat((double) elapsed, lessThanOrEqualTo((double) BaseApi.SLA_MS));

        Response getAfter = BaseApi.givenSpec().when().get("/pet/{id}", petId);
        assertThat(getAfter.statusCode(), anyOf(is(404), is(400)));
    }

    // Negative cases

    @Test @Order(6) @Story("Get non-existing pet")
    void getNonExisting() {
        Response r = BaseApi.givenSpec().when().get("/pet/{id}", 999999999999L);
        Allure.addAttachment("Negative get response", r.asString());
        assertThat(r.statusCode(), anyOf(is(404), is(400)));
    }

    @Test @Order(7) @Story("Create with missing fields")
    void createMissingFields() {
        Response r = BaseApi.givenSpec().body("{}").when().post("/pet");
        Allure.addAttachment("Negative create response", r.asString());
        assertThat(r.statusCode(), anyOf(is(400), is(405), is(500)));
    }
}
