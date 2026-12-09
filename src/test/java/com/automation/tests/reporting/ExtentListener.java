package com.automation.tests.reporting;
import com.aventstack.extentreports.*;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;
public class ExtentListener implements ConcurrentEventListener {
 private final ExtentReports report=new ExtentReports();
 private final ConcurrentHashMap<UUID,ExtentTest> tests=new ConcurrentHashMap<>();
 /** Configures report output. */
 public ExtentListener(){report.attachReporter(new ExtentSparkReporter("target/extent.html"));}
 /** Registers scenario and step reporting events. */
 public void setEventPublisher(EventPublisher p){
 p.registerHandlerFor(TestCaseStarted.class,e->tests.put(e.getTestCase().getId(),report.createTest(e.getTestCase().getName())));
 p.registerHandlerFor(TestStepFinished.class,e->{if(e.getTestStep() instanceof PickleStepTestStep step){ExtentTest t=tests.get(e.getTestCase().getId());String name=step.getStep().getText();switch(e.getResult().getStatus()){case PASSED->t.pass(name);case FAILED->t.fail(name+": "+e.getResult().getError());default->t.skip(name);}}});
 p.registerHandlerFor(EmbedEvent.class,e->{ExtentTest t=tests.get(e.getTestCase().getId());if(t!=null&&"image/png".equals(e.getMediaType()))t.addScreenCaptureFromBase64String(java.util.Base64.getEncoder().encodeToString(e.getData()));});
 p.registerHandlerFor(TestCaseFinished.class,e->{ExtentTest t=tests.remove(e.getTestCase().getId());if(e.getResult().getStatus()==io.cucumber.plugin.event.Status.FAILED)t.fail(String.valueOf(e.getResult().getError()));});
 p.registerHandlerFor(TestRunFinished.class,e->report.flush());
 }
}