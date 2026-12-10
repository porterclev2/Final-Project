import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import acceptance.UseCaseAcceptanceTest;
import analysis.AverageStatisticTest;
import analysis.DistanceStatisticTest;
import analysis.DurationStatisticTest;
import analysis.MaxStatisticTest;
import analysis.TripSummaryTest;
import app.ObdAppTest;
import model.ReadingTest;
import model.SensorTypeTest;
import model.SessionTest;
import model.TroubleCodeTest;
import monitor.LiveMonitorTest;
import monitor.SessionRecorderTest;
import obd.ConnectionFactoryTest;
import obd.DtcDictionaryTest;
import obd.Elm327AdapterTest;
import obd.SimulatedObdConnectionTest;
import service.ObdAnalyticsFacadeTest;
import storage.CsvSessionFileTest;
import storage.ImportResultTest;
import storage.InvalidFileExceptionTest;
import storage.SessionRepositoryTest;

@Suite
@SelectClasses({ReadingTest.class, SensorTypeTest.class, SessionTest.class, TroubleCodeTest.class, SimulatedObdConnectionTest.class, ConnectionFactoryTest.class,
        Elm327AdapterTest.class, DtcDictionaryTest.class, LiveMonitorTest.class,
        SessionRecorderTest.class, ImportResultTest.class, InvalidFileExceptionTest.class, CsvSessionFileTest.class,
        SessionRepositoryTest.class, DurationStatisticTest.class, DistanceStatisticTest.class, AverageStatisticTest.class,
        MaxStatisticTest.class, TripSummaryTest.class, ObdAnalyticsFacadeTest.class, ObdAppTest.class, UseCaseAcceptanceTest.class})
public class CompleteUnitTest {

}
