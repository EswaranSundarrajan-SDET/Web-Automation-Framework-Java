package com.automation.framework.api;
import io.restassured.RestAssured;
import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;
import com.automation.framework.utils.Retry;
import com.automation.framework.errors.AutomationException;
import com.automation.framework.config.Config;
public final class ApiClient {
 private final String baseUrl;
 /** Configures a reusable client for any service. */
 public ApiClient(String baseUrl){this.baseUrl=baseUrl;}
 /** Builds an independent request with optional query and path parameters and authentication headers. */
 public Response send(Method method,String path,Map<String,String> headers,Map<String,?> query,Map<String,?> parameters,Object body){
 RequestSpecification request=RestAssured.given().baseUri(baseUrl).accept("application/json").contentType("application/json").headers(headers).queryParams(query).pathParams(parameters);
 if(body!=null)request.body(body);
 int attempts=method==Method.GET?Integer.parseInt(Config.get("api.retry.attempts","3")):1;
 return Retry.run("API "+method,attempts,300,e->e instanceof TransientResponse||hasIoCause(e),()->{
 Response response=request.request(method,path);
 if(method==Method.GET && (response.statusCode()==502||response.statusCode()==503||response.statusCode()==504))throw new TransientResponse(response);
 return response;
 });
 }
 /** Detects transport failures without retrying arbitrary programming errors. */
 private static boolean hasIoCause(Throwable e){for(Throwable t=e;t!=null;t=t.getCause())if(t instanceof java.io.IOException)return true;return false;}
 private static class TransientResponse extends RuntimeException {
 TransientResponse(Response response){super("Transient HTTP status "+response.statusCode());}
 }
 public Response get(String path,Map<String,String> headers){return send(Method.GET,path,headers,Map.of(),Map.of(),null);}
 public Response post(String path,Map<String,String> headers,Object body){return send(Method.POST,path,headers,Map.of(),Map.of(),body);}
 public Response put(String path,Map<String,String> headers,Object body){return send(Method.PUT,path,headers,Map.of(),Map.of(),body);}
 public Response patch(String path,Map<String,String> headers,Object body){return send(Method.PATCH,path,headers,Map.of(),Map.of(),body);}
}