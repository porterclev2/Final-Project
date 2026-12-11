package ui;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import service.ObdAnalyticsFacade;

public abstract class ConsoleTestSupport {

    @TempDir
    Path directory;

    String previousDirectory;
    ObdAnalyticsFacade facade;

    @BeforeEach
    public void setUpFacade() {
        previousDirectory = System.getProperty("obd.sessions.dir");
        System.setProperty("obd.sessions.dir", directory.resolve("sessions").toString());
        facade = new ObdAnalyticsFacade();
    }

    @AfterEach
    public void tearDownFacade() {
        facade.disconnect();
        if (previousDirectory == null) {
            System.clearProperty("obd.sessions.dir");
        } else {
            System.setProperty("obd.sessions.dir", previousDirectory);
        }
    }

    Scanner input(String... lines) {
        return new Scanner(String.join(System.lineSeparator(), lines) + System.lineSeparator());
    }

    String capture(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out, true));
        try {
            action.run();
        } finally {
            System.setOut(original);
        }
        return out.toString();
    }

    Path importCsv(String name, String... lines) throws IOException {
        Path file = directory.resolve(name);
        Files.write(file, List.of(lines));
        facade.importCsv(file);
        return file;
    }
}
