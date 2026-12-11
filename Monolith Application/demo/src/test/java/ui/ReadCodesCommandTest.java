package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import obd.ConnectionFactory;

public class ReadCodesCommandTest extends ConsoleTestSupport {

    @Test
    public void testLabel() {
        assertEquals("Read Codes", new ReadCodesCommand(facade).label());
    }

    @Test
    public void testExecuteRequiresConnection() {
        assertEquals("Not connected. Choose Connect first", capture(new ReadCodesCommand(facade)::execute).strip());
    }

    @Test
    public void testExecutePrintsCodesWithDescriptions() {
        facade.connect(ConnectionFactory.SIMULATED);
        String nl = System.lineSeparator();
        assertEquals("P0301  Cylinder 1 misfire detected" + nl
                + "P0420  Catalyst system efficiency below threshold (bank 1)" + nl,
                capture(new ReadCodesCommand(facade)::execute));
    }
}
