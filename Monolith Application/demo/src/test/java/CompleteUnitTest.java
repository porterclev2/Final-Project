import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import acceptance.UseCaseAcceptanceTest;
import app.ObdAppTest;
import model.ReadingTest;
import model.SensorTypeTest;
import model.SessionTest;
import monitor.LiveMonitorTest;
import monitor.SessionRecorderTest;
import obd.ConnectionFactoryTest;
import obd.DtcDictionaryTest;
import obd.Elm327AdapterTest;
import obd.SimulatedObdConnectionTest;

@Suite
@SelectClasses({ReadingTest.class, SensorTypeTest.class, SessionTest.class, SimulatedObdConnectionTest.class, ConnectionFactoryTest.class,
        Elm327AdapterTest.class, DtcDictionaryTest.class, LiveMonitorTest.class,
        SessionRecorderTest.class, ObdAppTest.class, UseCaseAcceptanceTest.class})
public class CompleteUnitTest {

}
