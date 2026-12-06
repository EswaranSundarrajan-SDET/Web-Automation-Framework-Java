package com.automation.framework.api;
import io.restassured.RestAssured;
import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;
public final class ApiClient {
 private final String baseUrl;
 /** Stores the service URL without changing global REST Assured state. */
 public ApiClient(String baseUrl){this.baseUrl=baseUrl;}
 /** Sends an isolated JSON request with optional headers and body. */
 private Response send(Method method,String path,Map<String,String> headers,Object body){
 RequestSpecification request=RestAssured.given().baseUri(baseUrl).accept("application/json").contentType("application/json").headers(headers);
 if(body!=null)request.body(body);
 return request.request(method,path);
 }
 /** Reads a resource. */
 public Response get(String path,Map<String,String> headers){return send(Method.GET,path,headers,null);}
 /** Creates a resource. */
 public Response post(String path,Map<String,String> headers,Object body){return send(Method.POST,path,headers,body);}
 /** Replaces a resource. */
 public Response put(String path,Map<String,String> headers,Object body){return send(Method.PUT,path,headers,body);}
 /** Partially updates a resource. */
 public Response patch(String path,Map<String,String> headers,Object body){return send(Method.PATCH,path,headers,body);}
}