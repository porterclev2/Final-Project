import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import acceptance.UseCaseAcceptanceTest;
import app.BleObdReaderTest;
import app.ObdAppTest;
import model.ReadingTest;
import model.SensorTypeTest;
import model.SessionTest;

@Suite
@SelectClasses({ReadingTest.class, SensorTypeTest.class, SessionTest.class, BleObdReaderTest.class, ObdAppTest.class, UseCaseAcceptanceTest.class})
public class CompleteUnitTest {

}
