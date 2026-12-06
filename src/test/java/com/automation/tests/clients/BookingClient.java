package com.automation.tests.clients;
import com.automation.framework.api.ApiClient;
import com.automation.framework.config.Config;
import io.restassured.response.Response;
import java.util.Map;
public class BookingClient {
 private final ApiClient api=new ApiClient(Config.get("api.url","https://restful-booker.herokuapp.com"));
 /** Creates a booking. */
 public Response create(Object body){return api.post("/booking",Map.of(),body);}
 /** Retrieves a booking by ID. */
 public Response get(int id){return api.get("/booking/"+id,Map.of());}
 /** Obtains a demo authentication token. */
 public String token(){return api.post("/auth",Map.of(),Map.of("username","admin","password","password123")).then().statusCode(200).extract().path("token");}
 /** Replaces a booking using its authentication token. */
 public Response replace(int id,String token,Object body){return api.put("/booking/"+id,Map.of("Cookie","token="+token),body);}
 /** Updates selected booking fields. */
 public Response update(int id,String token,Object body){return api.patch("/booking/"+id,Map.of("Cookie","token="+token),body);}
}