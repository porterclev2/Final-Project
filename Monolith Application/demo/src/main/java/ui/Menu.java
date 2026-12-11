package ui;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

public class Menu {
    private final Map<String, MenuCommand> commands = new LinkedHashMap<>();
    private final Scanner scanner;

    public Menu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void register(String key, MenuCommand command) {
        commands.put(key, command);
    }

    public void run() {
        while (true) {
            System.out.println();
            for (Map.Entry<String, MenuCommand> entry : commands.entrySet()) {
                System.out.println(entry.getKey() + ". " + entry.getValue().label());
            }
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String choice = scanner.nextLine().trim();
            if (choice.equals("0")) {
                return;
            }
            MenuCommand command = commands.get(choice);
            if (command == null) {
                System.out.println("Invalid choice");
            } else {
                command.execute();
            }
        }
    }
}
