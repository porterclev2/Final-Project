import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import telescope.RabbitConfigTest;
import telescope.TelescopeApplicationTest;
import telescope.TelescopeTest;
import telescope.TelescopeWorkerTest;
import telescope.command.ExposeCommandTest;
import telescope.command.ObservationSequencerTest;
import telescope.command.ParkCommandTest;
import telescope.command.SlewCommandTest;
import telescope.hardware.FaultInjectorTest;
import telescope.hardware.MountTest;
import telescope.hardware.ScaledPacerTest;
import telescope.hardware.TargetTest;
import telescope.hardware.TelescopeFaultExceptionTest;
import telescope.state.ExposingStateTest;
import telescope.state.FaultStateTest;
import telescope.state.ParkedStateTest;
import telescope.state.SlewingStateTest;
import telescope.state.TrackingStateTest;

@Suite
@SelectClasses({TelescopeApplicationTest.class, TelescopeWorkerTest.class, RabbitConfigTest.class, TelescopeTest.class,
        ExposeCommandTest.class, ObservationSequencerTest.class, ParkCommandTest.class, SlewCommandTest.class,
        FaultInjectorTest.class, MountTest.class, ScaledPacerTest.class, TargetTest.class, TelescopeFaultExceptionTest.class,
        ExposingStateTest.class, FaultStateTest.class, ParkedStateTest.class, SlewingStateTest.class, TrackingStateTest.class})
public class CompleteUnitTest {

}
