package com.automation.tests.frameworkvalidation;
import com.automation.framework.drivers.DriverFactory;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.openqa.selenium.remote.RemoteWebDriver;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import com.fasterxml.jackson.databind.ObjectMapper;
/** Repeated session creation and cleanup; checks Grid slots and thread-local state. */
public class GridLifecycleTest {
 @Test public void repeatedCleanup()throws Exception{
 if(!Boolean.getBoolean("verify.grid.lifecycle"))throw new org.testng.SkipException("Grid lifecycle check is opt-in");
 int cycles=Integer.getInteger("grid.lifecycle.cycles",20);
 for(int i=0;i<cycles;i++){
 try{DriverFactory.start();Assert.assertNotNull(((RemoteWebDriver)DriverFactory.get()).getSessionId());}finally{DriverFactory.stop();}
 try{DriverFactory.get();Assert.fail("ThreadLocal driver leaked");}catch(IllegalStateException expected){}
 }
 var client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
 var request=HttpRequest.newBuilder(URI.create(System.getProperty("grid.url","http://localhost:4444")+"/status")).timeout(Duration.ofSeconds(10)).build();
 var root=new ObjectMapper().readTree(client.send(request,HttpResponse.BodyHandlers.ofString()).body());
 for(var node:root.path("value").path("nodes"))for(var slot:node.path("slots"))Assert.assertTrue(slot.path("session").isNull(),"Grid session leaked");
 System.out.println("Lifecycle cycles completed: "+cycles);
 }
}