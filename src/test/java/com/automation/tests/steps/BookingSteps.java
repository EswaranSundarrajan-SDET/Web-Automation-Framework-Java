package com.automation.tests.steps;
import io.cucumber.java.en.*;
import com.automation.framework.api.ApiClient;
import com.automation.framework.config.Config;
import io.restassured.response.Response;
import java.util.Map;
import com.automation.framework.utils.TestDataReader;
import org.testng.Assert;
public class BookingSteps {
 private final ApiClient client=new ApiClient(Config.get("api.url","https://restful-booker.herokuapp.com"));
 private int id; private Response response;
 /** Reads an application-specific JSON payload from test resources. */
 private String payload(String name) {
 return TestDataReader.json("testdata/"+name).toString();
 }
 /** Obtains demo credentials as a token for authenticated requests. */
 private Map<String,String> auth(){String token=client.post("/auth",Map.of(),Map.of("username","admin","password","password123")).then().statusCode(200).extract().path("token");Assert.assertTrue(token!=null&&!token.isBlank(),"Authentication did not return a token");return Map.of("Cookie","token="+token);}
 @Given("I create a booking") public void create() {response=client.post("/booking",Map.of(),payload("booking.json"));response.then().statusCode(200);id=response.jsonPath().getInt("bookingid");Assert.assertTrue(id>0,"Booking ID must be positive");}
 @When("I retrieve the booking") public void retrieve(){response=client.get("/booking/"+id,Map.of());}
 @When("I update the booking name") public void update(){response=client.patch("/booking/"+id,auth(),Map.of("firstname","Jane"));}
 @When("I replace the booking") public void replace() {response=client.put("/booking/"+id,auth(),payload("booking-update.json"));}
 @Then("the booking name is {string}") public void verify(String name){response.then().statusCode(200);Assert.assertEquals(response.jsonPath().getString("firstname"),name);}
}
