package ui;

import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Scanner;

import service.ObdAnalyticsFacade;
import storage.ImportResult;
import storage.InvalidFileException;

public class ImportCommand implements MenuCommand {
    private final ObdAnalyticsFacade facade;
    private final Scanner scanner;

    public ImportCommand(ObdAnalyticsFacade facade, Scanner scanner) {
        this.facade = facade;
        this.scanner = scanner;
    }

    @Override
    public String label() {
        return "Import CSV";
    }

    @Override
    public void execute() {
        System.out.print("CSV file path: ");
        String input = scanner.nextLine().trim();
        ImportResult result;
        try {
            result = facade.importCsv(Path.of(input));
        } catch (InvalidFileException e) {
            System.out.println(e.getMessage());
            return;
        } catch (IOException | InvalidPathException e) {
            System.out.println("Could not read " + input);
            return;
        }
        System.out.println("Imported " + result.session().size() + " readings, skipped " + result.skippedRows() + " rows");
    }
}
