package datadog.example;

import datadog.trace.api.civisibility.CIVisibility;
import datadog.trace.api.civisibility.DDTest;
import datadog.trace.api.civisibility.DDTestModule;
import datadog.trace.api.civisibility.DDTestSession;
import datadog.trace.api.civisibility.DDTestSuite;
import java.lang.reflect.Method;

// the null arguments in the calls below are optional startTime/endTime values:
// when they are not specified, current time is used
public class ManualTest {

  public static void main(String[] args) throws Exception {
    DDTestSession testSession = CIVisibility.startSession("my-project-name", "my-test-framework", null);
    testSession.setTag("my-tag", "additional-session-metadata");
    try {
      runTestModule(testSession);
    } finally {
      testSession.end(null);
    }
  }

  private static void runTestModule(DDTestSession testSession) throws Exception {
    DDTestModule testModule = testSession.testModuleStart("my-module", null);
    testModule.setTag("my-module-tag", "additional-module-metadata");
    try {
      runFirstTestSuite(testModule);
      runSecondTestSuite(testModule);
    } finally {
      testModule.end(null);
    }
  }

  private static void runFirstTestSuite(DDTestModule testModule) throws Exception {
    DDTestSuite testSuite = testModule.testSuiteStart("my-suite", ManualTest.class, null);
    testSuite.setTag("my-suite-tag", "additional-suite-metadata");
    try {
      runTestCase(testSuite);
    } finally {
      testSuite.end(null);
    }
  }

  private static void runTestCase(DDTestSuite testSuite) throws Exception {
    Method myTestCaseMethod = ManualTest.class.getDeclaredMethod("myTestCase");
    DDTest ddTest = testSuite.testStart("myTestCase", myTestCaseMethod, null);
    ddTest.setTag("my-test-case-tag", "additional-test-case-metadata");
    ddTest.setTag("my-test-case-tag", "more-test-case-metadata");
    try {
      myTestCase();
    } catch (Exception e) {
      ddTest.setErrorInfo(e); // pass error info to mark test case as failed
    } finally {
      ddTest.end(null);
    }
  }

  private static void myTestCase() throws Exception {
    // run some test logic
  }

  private static void runSecondTestSuite(DDTestModule testModule) {
    DDTestSuite secondTestSuite = testModule.testSuiteStart("my-second-suite", ManualTest.class, null);
    secondTestSuite.setSkipReason("this test suite is skipped"); // pass skip reason to mark test suite as skipped
    secondTestSuite.end(null);
  }
}
