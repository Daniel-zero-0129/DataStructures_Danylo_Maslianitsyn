package hospital;

import hospital.data.PatientDataset;
import hospital.model.Patient;
import hospital.service.HospitalReport;
import hospital.service.HospitalSystem;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String DEFAULT_DATASET = "data/patients.csv";

    public static void main(String[] args) {
        HospitalSystem system = new HospitalSystem();
        Scanner scanner = new Scanner(System.in);

        System.out.println("====================================================");
        System.out.println("   Hospital Patient Priority Management System");
        System.out.println("====================================================");

        boolean running = true;
        while (running) {
            printMenu(system);
            int choice = readInt(scanner, "Select an option: ", 0, 8);
            System.out.println();

            switch (choice) {
                case 1:
                    handleLoadDataset(system);
                    break;
                case 2:
                    handleRegisterPatient(system, scanner);
                    break;
                case 3:
                    handleTreatNext(system);
                    break;
                case 4:
                    handleTreatAll(system);
                    break;
                case 5:
                    handleShowWaitingList(system);
                    break;
                case 6:
                    handleFindPatient(system, scanner);
                    break;
                case 7:
                    handleShowReports(system);
                    break;
                case 8:
                    handleComparePolicies();
                    break;
                case 0:
                    running = false;
                    System.out.println("Exiting system. Goodbye!");
                    break;
            }
            System.out.println();
        }
        scanner.close();
    }

    private static void printMenu(HospitalSystem system) {
        System.out.printf("Status -> Registered: %d | Waiting: %d | Treated: %d | Clock: %d min%n",
                system.getTotalRegistered(), system.getWaitingCount(),
                system.getTreatedCount(), system.getCurrentTime());
        System.out.println("----------------------------------------------------");
        System.out.println("1. Load patient dataset (" + DEFAULT_DATASET + ")");
        System.out.println("2. Register a new patient");
        System.out.println("3. Treat next patient (highest priority)");
        System.out.println("4. Treat all waiting patients");
        System.out.println("5. Display current waiting list (priority order)");
        System.out.println("6. Find patient by ID");
        System.out.println("7. End-of-shift reports (waiting times & longest waits)");
        System.out.println("8. Compare Priority Queue vs. FIFO Queue on dataset");
        System.out.println("0. Exit");
        System.out.println("----------------------------------------------------");
    }

    private static void handleLoadDataset(HospitalSystem system) {
        try {
            File file = new File(DEFAULT_DATASET);
            if (!file.exists()) {
                PatientDataset.generateToFile(DEFAULT_DATASET, 120, 42L);
                System.out.println("Dataset file not found. Generated new dataset with 120 patients.");
            }
            List<Patient> loaded = PatientDataset.loadFromFile(DEFAULT_DATASET);
            int added = system.loadPatients(loaded);
            System.out.println("Loaded " + added + " new patients from " + DEFAULT_DATASET + ".");
        } catch (IOException e) {
            System.out.println("Error loading dataset: " + e.getMessage());
        }
    }

    private static void handleRegisterPatient(HospitalSystem system, Scanner scanner) {
        String id = readNonEmptyString(scanner, "Enter Patient ID (e.g. P0999): ");
        String name = readNonEmptyString(scanner, "Enter Patient Name: ");
        int urgency = readInt(scanner, "Enter Urgency Level (1 = critical .. 5 = non-urgent): ", 1, 5);
        int arrival = readInt(scanner, "Enter Arrival Time in minutes (>= 0): ", 0, Integer.MAX_VALUE);

        try {
            Patient patient = new Patient(id, name, urgency, arrival);
            system.registerPatient(patient);
            System.out.println("Registered successfully: " + patient);
        } catch (IllegalArgumentException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    private static void handleTreatNext(HospitalSystem system) {
        Patient treated = system.treatNextPatient();
        if (treated == null) {
            System.out.println("No patients are currently waiting.");
        } else {
            System.out.println("Treated patient: " + treated);
        }
    }

    private static void handleTreatAll(HospitalSystem system) {
        int count = system.treatAllWaiting();
        if (count == 0) {
            System.out.println("No patients were waiting.");
        } else {
            System.out.println("Treated all " + count + " waiting patients.");
        }
    }

    private static void handleShowWaitingList(HospitalSystem system) {
        List<Patient> waiting = system.getWaitingListInPriorityOrder();
        if (waiting.isEmpty()) {
            System.out.println("Waiting list is empty.");
            return;
        }
        System.out.println("Current Waiting List (" + waiting.size() + " patients, priority order):");
        for (int i = 0; i < waiting.size(); i++) {
            System.out.printf("%3d. %s%n", i + 1, waiting.get(i));
        }
    }

    private static void handleFindPatient(HospitalSystem system, Scanner scanner) {
        String id = readNonEmptyString(scanner, "Enter Patient ID to search: ");
        Patient patient = system.findPatientById(id);
        if (patient == null) {
            System.out.println("No patient found with ID: " + id);
        } else {
            System.out.println("Patient record found:");
            System.out.println(patient);
        }
    }

    private static void handleShowReports(HospitalSystem system) {
        if (system.getTreatedCount() == 0) {
            System.out.println("No patients have been treated yet.");
            return;
        }
        HospitalReport report = system.generateReport();
        System.out.println(report.formatTable());

        System.out.println("Top 5 Longest Waiting Patients (via algs4 MaxPQ):");
        List<Patient> topWait = system.getTopLongestWaiting(5);
        for (int i = 0; i < topWait.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, topWait.get(i));
        }

        Patient[] sorted = system.getTreatedSortedByWaitingTime();
        System.out.println("\nFirst 5 Treated Patients Sorted by Waiting Time (via algs4 Merge.sort):");
        int limit = Math.min(5, sorted.length);
        for (int i = 0; i < limit; i++) {
            System.out.printf("%d. %s%n", i + 1, sorted[i]);
        }
    }

    private static void handleComparePolicies() {
        try {
            File file = new File(DEFAULT_DATASET);
            if (!file.exists()) {
                PatientDataset.generateToFile(DEFAULT_DATASET, 120, 42L);
            }
            List<Patient> dataset = PatientDataset.loadFromFile(DEFAULT_DATASET);

            HospitalReport customPqReport = HospitalSystem.simulateShiftWithCustomPQ(
                    dataset, HospitalSystem.DEFAULT_TREATMENT_DURATION);
            HospitalReport algs4PqReport = HospitalSystem.simulateShiftWithAlgs4PQ(
                    dataset, HospitalSystem.DEFAULT_TREATMENT_DURATION);
            HospitalReport fifoReport = HospitalSystem.simulateShiftWithFIFO(
                    dataset, HospitalSystem.DEFAULT_TREATMENT_DURATION);

            System.out.println(customPqReport.formatTable());
            System.out.println(algs4PqReport.formatTable());
            System.out.println(fifoReport.formatTable());
        } catch (IOException e) {
            System.out.println("Error reading dataset: " + e.getMessage());
        }
    }

    private static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value < min || value > max) {
                    System.out.printf("Please enter a number between %d and %d.%n", min, max);
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid integer.");
            }
        }
    }

    private static String readNonEmptyString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }
}