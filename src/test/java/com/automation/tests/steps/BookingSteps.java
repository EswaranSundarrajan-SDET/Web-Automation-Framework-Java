package com.automation.tests.steps;
import io.cucumber.java.en.*;
import com.automation.framework.api.ApiClient;
import com.automation.framework.config.Config;
import io.restassured.response.Response;
import java.util.Map;
import java.io.InputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.testng.Assert;
public class BookingSteps {
 private final ApiClient client=new ApiClient(Config.get("api.url","https://restful-booker.herokuapp.com"));
 private int id; private Response response;
 /** Reads an application-specific JSON payload from test resources. */
 private String payload(String name) throws IOException {
 try(InputStream in=getClass().getResourceAsStream("/testdata/"+name)){if(in==null)throw new IOException("Missing test data: "+name);return new String(in.readAllBytes(),StandardCharsets.UTF_8);}
 }
 /** Obtains demo credentials as a token for authenticated requests. */
 private Map<String,String> auth(){String token=client.post("/auth",Map.of(),Map.of("username","admin","password","password123")).then().statusCode(200).extract().path("token");return Map.of("Cookie","token="+token);}
 @Given("I create a booking") public void create() throws IOException {response=client.post("/booking",Map.of(),payload("booking.json"));response.then().statusCode(200);id=response.jsonPath().getInt("bookingid");}
 @When("I retrieve the booking") public void retrieve(){response=client.get("/booking/"+id,Map.of());}
 @When("I update the booking name") public void update(){response=client.patch("/booking/"+id,auth(),Map.of("firstname","Jane"));}
 @When("I replace the booking") public void replace() throws IOException {response=client.put("/booking/"+id,auth(),payload("booking-update.json"));}
 @Then("the booking name is {string}") public void verify(String name){response.then().statusCode(200);Assert.assertEquals(response.jsonPath().getString("firstname"),name);}
}