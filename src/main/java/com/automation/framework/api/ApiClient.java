package com.automation.framework.api;
import io.restassured.RestAssured;
import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;
public final class ApiClient {
 private final String baseUrl;
 /** Configures a reusable client for any service. */
 public ApiClient(String baseUrl){this.baseUrl=baseUrl;}
 /** Builds an independent request with optional query and path parameters and authentication headers. */
 public Response send(Method method,String path,Map<String,String> headers,Map<String,?> query,Map<String,?> parameters,Object body){
 RequestSpecification request=RestAssured.given().baseUri(baseUrl).accept("application/json").contentType("application/json").headers(headers).queryParams(query).pathParams(parameters);
 if(body!=null)request.body(body);
 return request.request(method,path);
 }
 public Response get(String path,Map<String,String> headers){return send(Method.GET,path,headers,Map.of(),Map.of(),null);}
 public Response post(String path,Map<String,String> headers,Object body){return send(Method.POST,path,headers,Map.of(),Map.of(),body);}
 public Response put(String path,Map<String,String> headers,Object body){return send(Method.PUT,path,headers,Map.of(),Map.of(),body);}
 public Response patch(String path,Map<String,String> headers,Object body){return send(Method.PATCH,path,headers,Map.of(),Map.of(),body);}
}