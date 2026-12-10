import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import acceptance.UseCaseAcceptanceTest;
import app.BleObdReaderTest;
import app.ObdAppTest;
import model.ReadingTest;
import model.SensorTypeTest;
import model.SessionTest;
import obd.ConnectionFactoryTest;
import obd.SimulatedObdConnectionTest;

@Suite
@SelectClasses({ReadingTest.class, SensorTypeTest.class, SessionTest.class, SimulatedObdConnectionTest.class, ConnectionFactoryTest.class,
        BleObdReaderTest.class, ObdAppTest.class, UseCaseAcceptanceTest.class})
public class CompleteUnitTest {

}
