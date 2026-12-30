package hospital.benchmark;

import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.Queue;
import hospital.data.PatientDataset;
import hospital.model.Patient;
import hospital.model.PatientPriorityComparator;
import hospital.service.HospitalReport;
import hospital.service.HospitalSystem;
import hospital.structures.CustomMinPQ;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class HospitalBenchmark {
    private static final String DATASET_PATH = "data/patients.csv";
    private static final int[] BENCHMARK_SIZES = {1000, 5000, 10000, 25000, 50000, 100000};
    private static final int TRIALS = 5;

    public static void main(String[] args) throws IOException {
        runWaitingTimeComparison();
        System.out.println();
        runOperationTimingBenchmark();
    }

    private static void runWaitingTimeComparison() throws IOException {
        File file = new File(DATASET_PATH);
        if (!file.exists()) {
            PatientDataset.generateToFile(DATASET_PATH, 120, 42L);
        }
        List<Patient> dataset = PatientDataset.loadFromFile(DATASET_PATH);

        HospitalReport customPQ = HospitalSystem.simulateShiftWithCustomPQ(
                dataset, HospitalSystem.DEFAULT_TREATMENT_DURATION);
        HospitalReport algs4PQ = HospitalSystem.simulateShiftWithAlgs4PQ(
                dataset, HospitalSystem.DEFAULT_TREATMENT_DURATION);
        HospitalReport fifo = HospitalSystem.simulateShiftWithFIFO(
                dataset, HospitalSystem.DEFAULT_TREATMENT_DURATION);

        System.out.println("=== PART 1: Waiting Time Comparison on data/patients.csv (N = " + dataset.size() + ") ===");
        System.out.println(customPQ.formatTable());
        System.out.println(algs4PQ.formatTable());
        System.out.println(fifo.formatTable());

        System.out.println("Side-by-Side Urgency Comparison (Priority Queue vs. FIFO Queue):");
        System.out.println("+---------+-------+---------------+---------------+---------------+---------------+");
        System.out.println("| Urgency | Count | PQ Avg (min)  | FIFO Avg (min)| PQ Max (min)  | FIFO Max (min)|");
        System.out.println("+---------+-------+---------------+---------------+---------------+---------------+");
        for (int u = 1; u <= 5; u++) {
            System.out.printf("|    %d    | %5d | %13.2f | %13.2f | %13d | %13d |%n",
                    u,
                    customPQ.getCountForUrgency(u),
                    customPQ.getAvgWaitForUrgency(u),
                    fifo.getAvgWaitForUrgency(u),
                    customPQ.getMaxWaitForUrgency(u),
                    fifo.getMaxWaitForUrgency(u));
        }
        System.out.println("+---------+-------+---------------+---------------+---------------+---------------+");
    }

    private static void runOperationTimingBenchmark() {
        PatientPriorityComparator comp = new PatientPriorityComparator();

        // JVM warm-up
        Patient[] warmup = PatientDataset.generateInMemory(5000, 99L);
        measureCustomMinPQ(warmup, comp);
        measureAlgs4MinPQ(warmup, comp);
        measureFIFOQueue(warmup);

        System.out.println("=== PART 2: Execution Time Benchmark (N inserts + N removes, avg of " + TRIALS + " runs) ===");
        System.out.println("+----------+-------------------+-------------------+-------------------+");
        System.out.println("|    N     | CustomMinPQ (ms)  | algs4 MinPQ (ms)  | FIFO Queue (ms)   |");
        System.out.println("+----------+-------------------+-------------------+-------------------+");

        for (int n : BENCHMARK_SIZES) {
            Patient[] data = PatientDataset.generateInMemory(n, 42L);

            double customTotal = 0.0;
            double algs4Total = 0.0;
            double fifoTotal = 0.0;

            for (int t = 0; t < TRIALS; t++) {
                customTotal += measureCustomMinPQ(data, comp);
                algs4Total += measureAlgs4MinPQ(data, comp);
                fifoTotal += measureFIFOQueue(data);
            }

            System.out.printf("| %8d | %17.3f | %17.3f | %17.3f |%n",
                    n, customTotal / TRIALS, algs4Total / TRIALS, fifoTotal / TRIALS);
        }
        System.out.println("+----------+-------------------+-------------------+-------------------+");

        System.out.println();
        System.out.println("=== PART 3: Full Shift Simulation Time (avg of 3 runs) ===");
        System.out.println("+----------+-------------------+-------------------+-------------------+");
        System.out.println("|    N     | CustomMinPQ (ms)  | algs4 MinPQ (ms)  | FIFO Queue (ms)   |");
        System.out.println("+----------+-------------------+-------------------+-------------------+");
        int[] simSizes = {100, 1000, 5000, 10000, 50000};
        for (int n : simSizes) {
            List<Patient> stream = Arrays.asList(PatientDataset.generateInMemory(n, 42L));
            double tCustom = 0.0;
            double tAlgs4 = 0.0;
            double tFifo = 0.0;

            for (int r = 0; r < 3; r++) {
                long s1 = System.nanoTime();
                HospitalSystem.simulateShiftWithCustomPQ(stream, 3);
                tCustom += (System.nanoTime() - s1) / 1_000_000.0;

                long s2 = System.nanoTime();
                HospitalSystem.simulateShiftWithAlgs4PQ(stream, 3);
                tAlgs4 += (System.nanoTime() - s2) / 1_000_000.0;

                long s3 = System.nanoTime();
                HospitalSystem.simulateShiftWithFIFO(stream, 3);
                tFifo += (System.nanoTime() - s3) / 1_000_000.0;
            }
            System.out.printf("| %8d | %17.3f | %17.3f | %17.3f |%n",
                    n, tCustom / 3.0, tAlgs4 / 3.0, tFifo / 3.0);
        }
        System.out.println("+----------+-------------------+-------------------+-------------------+");
    }

    private static double measureCustomMinPQ(Patient[] data, PatientPriorityComparator comp) {
        long start = System.nanoTime();
        CustomMinPQ<Patient> pq = new CustomMinPQ<>(comp);
        for (Patient p : data) {
            pq.insert(p);
        }
        while (!pq.isEmpty()) {
            pq.delMin();
        }
        return (System.nanoTime() - start) / 1_000_000.0;
    }

    private static double measureAlgs4MinPQ(Patient[] data, PatientPriorityComparator comp) {
        long start = System.nanoTime();
        MinPQ<Patient> pq = new MinPQ<>(comp);
        for (Patient p : data) {
            pq.insert(p);
        }
        while (!pq.isEmpty()) {
            pq.delMin();
        }
        return (System.nanoTime() - start) / 1_000_000.0;
    }

    private static double measureFIFOQueue(Patient[] data) {
        long start = System.nanoTime();
        Queue<Patient> q = new Queue<>();
        for (Patient p : data) {
            q.enqueue(p);
        }
        while (!q.isEmpty()) {
            q.dequeue();
        }
        return (System.nanoTime() - start) / 1_000_000.0;
    }
}