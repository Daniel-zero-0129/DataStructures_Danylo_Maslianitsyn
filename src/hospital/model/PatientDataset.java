package hospital.data;

import hospital.model.Patient;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PatientDataset {
    private static final String[] FIRST_NAMES = {
            "Alex", "Elena", "Marko", "Sofia", "Luka", "Mia", "Daniel", "Hana",
            "Ivan", "Nina", "Stefan", "Klara", "Filip", "Sara", "Viktor", "Ana",
            "David", "Maja", "Nikola", "Emma"
    };

    private static final String[] LAST_NAMES = {
            "Petrov", "Ivanova", "Kovacic", "Novak", "Stojanov", "Horvat", "Nikolic",
            "Jovanovic", "Popov", "Babic", "Todorov", "Kralj", "Maric", "Georgiev",
            "Vukovic", "Ristic", "Savic", "Dimitrov", "Zoric", "Milenkovic"
    };

    public static Patient[] generateInMemory(int count, long seed) {
        Random random = new Random(seed);
        Patient[] patients = new Patient[count];
        int currentArrival = 0;

        for (int i = 0; i < count; i++) {
            String id = String.format("P%04d", i + 1);
            String name = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)] + " "
                    + LAST_NAMES[random.nextInt(LAST_NAMES.length)];

            int roll = random.nextInt(100);
            int urgency;
            if (roll < 12) urgency = 1;
            else if (roll < 30) urgency = 2;
            else if (roll < 55) urgency = 3;
            else if (roll < 80) urgency = 4;
            else urgency = 5;

            if (i > 0) {
                currentArrival += random.nextInt(4);
            }
            patients[i] = new Patient(id, name, urgency, currentArrival);
        }
        return patients;
    }

    public static void generateToFile(String filePath, int count, long seed) throws IOException {
        File file = new File(filePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        Patient[] patients = generateInMemory(count, seed);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("id,name,urgency,arrivalTime");
            writer.newLine();
            for (Patient p : patients) {
                writer.write(p.toCsvRow());
                writer.newLine();
            }
        }
    }

    public static List<Patient> loadFromFile(String filePath) throws IOException {
        List<Patient> patients = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length != 4) continue;
                String id = parts[0].trim();
                String name = parts[1].trim();
                int urgency = Integer.parseInt(parts[2].trim());
                int arrivalTime = Integer.parseInt(parts[3].trim());
                patients.add(new Patient(id, name, urgency, arrivalTime));
            }
        }
        return patients;
    }

    public static void main(String[] args) {
        String path = "data/patients.csv";
        try {
            generateToFile(path, 120, 42L);
            List<Patient> loaded = loadFromFile(path);
            System.out.println("Generated and verified " + loaded.size() + " patients in " + path);
            System.out.println("First record: " + loaded.get(0));
            System.out.println("Last record:  " + loaded.get(loaded.size() - 1));
        } catch (IOException e) {
            System.err.println("Failed to generate dataset: " + e.getMessage());
        }
    }
}