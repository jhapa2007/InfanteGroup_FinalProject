package university;

import java.util.Scanner;

import university.controller.ConsoleController;
import university.controller.ConsoleInput;
import university.service.RecordService;

public final class UniversitySystem {
    private UniversitySystem() {
    }

    public static void main(String[] args) {
        RecordService service = new RecordService();
        // load the 5 sample people from the old system
        service.loadSampleData();

        Scanner scanner = new Scanner(System.in);
        try {
            new ConsoleController(service, new ConsoleInput(scanner)).run();
        } finally {
            scanner.close();
        }
    }
}
