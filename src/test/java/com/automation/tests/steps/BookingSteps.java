package com.automation.tests.steps;
import io.cucumber.java.en.*;
import com.automation.tests.clients.BookingClient;
import io.restassured.response.Response;
import java.util.Map;
import org.testng.Assert;
public class BookingSteps {
 private final BookingClient client=new BookingClient();
 private int id; private Response response;
 @Given("I create a booking") public void create(){response=client.create(Map.of("firstname","Jim","lastname","Brown","totalprice",111,"depositpaid",true,"bookingdates",Map.of("checkin","2027-01-01","checkout","2027-01-02"),"additionalneeds","Breakfast"));response.then().statusCode(200);id=response.jsonPath().getInt("bookingid");}
 @When("I retrieve the booking") public void retrieve(){response=client.get(id);}
 @When("I update the booking name") public void update(){response=client.update(id,client.token(),Map.of("firstname","Jane"));}
 @When("I replace the booking") public void replace(){response=client.replace(id,client.token(),Map.of("firstname","Jane","lastname","Brown","totalprice",120,"depositpaid",true,"bookingdates",Map.of("checkin","2027-01-01","checkout","2027-01-02")));}
 @Then("the booking name is {string}") public void verify(String name){response.then().statusCode(200);Assert.assertEquals(response.jsonPath().getString("firstname"),name);}
}