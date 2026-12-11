package acceptance;

import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import ui.ConsoleApp;

public class AppRunner implements AutoCloseable {
    private static final long TIMEOUT_MS = 10_000;

    private final PipedOutputStream input = new PipedOutputStream();
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final InputStream originalIn = System.in;
    private final Thread app;
    private int searchFrom;

    public AppRunner(Path sessionsDir) throws IOException {
        System.setProperty("obd.sessions.dir", sessionsDir.toString());
        System.setIn(new PipedInputStream(input, 64 * 1024));
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        app = new Thread(() -> ConsoleApp.main(new String[0]));
        app.setDaemon(true);
        app.start();
        waitFor("Choose: ");
    }

    public void send(String line) {
        try {
            input.write((line + System.lineSeparator()).getBytes(StandardCharsets.UTF_8));
            input.flush();
        } catch (IOException e) {
            fail("Could not send input: " + e.getMessage());
        }
    }

    public String waitFor(String text) {
        long deadline = System.currentTimeMillis() + TIMEOUT_MS;
        while (System.currentTimeMillis() < deadline) {
            String current = output();
            int index = current.indexOf(text, searchFrom);
            if (index >= 0) {
                String seen = current.substring(searchFrom, index + text.length());
                searchFrom = index + text.length();
                return seen;
            }
            try {
                Thread.sleep(20);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.setOut(originalOut);
        fail("Timed out waiting for \"" + text + "\". Output:\n" + output());
        return null;
    }

    public void connectSimulated() {
        send("1");
        waitFor("Device name");
        send("SIMULATED");
        waitFor("Connected to SIMULATED");
        waitFor("Choose: ");
    }

    public void importFile(Path file) {
        send("5");
        waitFor("CSV file path: ");
        send(file.toString());
        waitFor("Imported ");
        waitFor("Choose: ");
    }

    public String output() {
        return output.toString(StandardCharsets.UTF_8);
    }

    public boolean isRunning() {
        return app.isAlive();
    }

    public void join() throws InterruptedException {
        app.join(TIMEOUT_MS);
    }

    @Override
    public void close() throws Exception {
        try {
            if (app.isAlive()) {
                send("0");
            }
            input.close();
            app.join(TIMEOUT_MS);
        } finally {
            System.setOut(originalOut);
            System.setIn(originalIn);
        }
    }
}
