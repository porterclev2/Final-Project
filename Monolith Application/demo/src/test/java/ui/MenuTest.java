package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

public class MenuTest {

    List<String> executed = new ArrayList<>();

    private MenuCommand command(String label) {
        return new MenuCommand() {
            @Override
            public String label() {
                return label;
            }

            @Override
            public void execute() {
                executed.add(label);
            }
        };
    }

    private String run(Menu menu) {
        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out, true));
        try {
            menu.run();
        } finally {
            System.setOut(original);
        }
        return out.toString();
    }

    private Menu menu(String input) {
        Menu menu = new Menu(new Scanner(input));
        menu.register("1", command("Connect"));
        menu.register("2", command("Chart"));
        return menu;
    }

    @Test
    public void testConstructorRegistersNothing() {
        String output = run(new Menu(new Scanner("0\n")));
        assertTrue(output.strip().startsWith("0. Exit"), output);
    }

    @Test
    public void testRegisterListsCommandsInOrder() {
        String output = run(menu("0\n"));
        String nl = System.lineSeparator();
        assertTrue(output.contains("1. Connect" + nl + "2. Chart" + nl + "0. Exit" + nl + "Choose: "), output);
    }

    @Test
    public void testRegisterSameKeyReplacesCommand() {
        Menu menu = menu("1\n0\n");
        menu.register("1", command("Dashboard"));
        String output = run(menu);
        assertTrue(output.contains("1. Dashboard"));
        assertEquals(List.of("Dashboard"), executed);
    }

    @Test
    public void testRunExecutesChosenCommands() {
        run(menu("2\n 1 \n2\n0\n"));
        assertEquals(List.of("Chart", "Connect", "Chart"), executed);
    }

    @Test
    public void testRunRejectsInvalidChoice() {
        String output = run(menu("9\n0\n"));
        assertTrue(output.contains("Invalid choice"));
        assertTrue(executed.isEmpty());
    }

    @Test
    public void testRunStopsOnZero() {
        run(menu("0\n1\n"));
        assertTrue(executed.isEmpty());
    }

    @Test
    public void testRunStopsAtEndOfInput() {
        String output = run(menu("1\n"));
        assertEquals(List.of("Connect"), executed);
        assertTrue(output.endsWith("Choose: "), output);
    }
}
