package hospital.test;

import hospital.data.PatientDataset;
import hospital.model.Patient;
import hospital.model.PatientPriorityComparator;
import hospital.model.PatientStatus;
import hospital.service.HospitalReport;
import hospital.service.HospitalSystem;
import hospital.structures.CustomMinPQ;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;

public class HospitalSystemTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== Running Hospital System Test Suite ===");
        runTest("TC1: Priority Order & Arrival Tie-Breaking", HospitalSystemTest::testPriorityAndTieBreaking);
        runTest("TC2: Empty Queue Edge Cases", HospitalSystemTest::testEmptyQueueEdgeCases);
        runTest("TC3: Input Validation (Invalid Urgency, Empty Fields, Negative Time)", HospitalSystemTest::testInputValidation);
        runTest("TC4: Duplicate Patient ID Rejection", HospitalSystemTest::testDuplicateIdRejection);
        runTest("TC5: Patient Lookup by ID (Existing & Unknown)", HospitalSystemTest::testPatientLookup);
        runTest("TC6: Sorting (Merge.sort) & Top-K Longest Wait (MaxPQ)", HospitalSystemTest::testReportsAndSorting);
        runTest("TC7: CustomMinPQ vs algs4 MinPQ Equivalence & FIFO Comparison (N=100, 500, 1000)", HospitalSystemTest::testScalabilityAndEquivalence);

        System.out.println("==========================================");
        System.out.printf("Test Results: %d passed, %d failed (Total: %d)%n", passed, failed, passed + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runTest(String name, Runnable test) {
        try {
            test.run();
            System.out.println("[PASS] " + name);
            passed++;
        } catch (AssertionError | Exception e) {
            System.out.println("[FAIL] " + name + " -> " + e.getMessage());
            failed++;
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void testPriorityAndTieBreaking() {
        HospitalSystem sys = new HospitalSystem(5);
        sys.registerPatient(new Patient("P1", "NonUrgent Early", 5, 0));
        sys.registerPatient(new Patient("P2", "Critical Late", 1, 10));
        sys.registerPatient(new Patient("P3", "Critical Early", 1, 2));
        sys.registerPatient(new Patient("P4", "Moderate", 3, 1));

        assertTrue(sys.treatNextPatient().getId().equals("P3"), "Expected P3 (urgency 1, arrival 2) first.");
        assertTrue(sys.treatNextPatient().getId().equals("P2"), "Expected P2 (urgency 1, arrival 10) second.");
        assertTrue(sys.treatNextPatient().getId().equals("P4"), "Expected P4 (urgency 3) third.");
        assertTrue(sys.treatNextPatient().getId().equals("P1"), "Expected P1 (urgency 5) last.");
        assertTrue(sys.getWaitingCount() == 0 && sys.getTreatedCount() == 4, "Counts mismatch after treating all.");
    }

    private static void testEmptyQueueEdgeCases() {
        HospitalSystem sys = new HospitalSystem();
        assertTrue(sys.treatNextPatient() == null, "Treating from empty system must return null.");
        assertTrue(sys.getWaitingListInPriorityOrder().isEmpty(), "Waiting list must be empty.");

        CustomMinPQ<Patient> pq = new CustomMinPQ<>(new PatientPriorityComparator());
        boolean threw = false;
        try {
            pq.delMin();
        } catch (NoSuchElementException e) {
            threw = true;
        }
        assertTrue(threw, "CustomMinPQ.delMin() must throw NoSuchElementException when empty.");
    }

    private static void testInputValidation() {
        assertThrowsIllegalArg(() -> new Patient("", "Valid Name", 2, 0), "Empty ID");
        assertThrowsIllegalArg(() -> new Patient("P1", "   ", 2, 0), "Blank name");
        assertThrowsIllegalArg(() -> new Patient("P1", "Valid", 0, 0), "Urgency 0");
        assertThrowsIllegalArg(() -> new Patient("P1", "Valid", 6, 0), "Urgency 6");
        assertThrowsIllegalArg(() -> new Patient("P1", "Valid", 3, -5), "Negative arrival time");
    }

    private static void assertThrowsIllegalArg(Runnable action, String caseName) {
        try {
            action.run();
            throw new AssertionError("Expected IllegalArgumentException for: " + caseName);
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }

    private static void testDuplicateIdRejection() {
        HospitalSystem sys = new HospitalSystem();
        sys.registerPatient(new Patient("P001", "Alice", 2, 0));
        boolean rejected = false;
        try {
            sys.registerPatient(new Patient("P001", "Bob", 1, 1));
        } catch (IllegalArgumentException e) {
            rejected = true;
        }
        assertTrue(rejected, "Duplicate patient ID must be rejected.");
        assertTrue(sys.getTotalRegistered() == 1, "Total registered should remain 1.");
    }

    private static void testPatientLookup() {
        HospitalSystem sys = new HospitalSystem();
        sys.registerPatient(new Patient("P010", "Elena", 2, 5));

        Patient found = sys.findPatientById("P010");
        assertTrue(found != null && found.getStatus() == PatientStatus.WAITING, "Expected WAITING patient P010.");

        sys.treatNextPatient();
        assertTrue(sys.findPatientById("P010").getStatus() == PatientStatus.TREATED, "Expected TREATED status after processing.");
        assertTrue(sys.findPatientById("UNKNOWN") == null, "Unknown ID should return null.");
        assertTrue(sys.findPatientById("") == null, "Empty lookup ID should return null.");
    }

    private static void testReportsAndSorting() {
        HospitalSystem sys = new HospitalSystem(10);
        sys.registerPatient(new Patient("P1", "Low", 5, 0));
        sys.registerPatient(new Patient("P2", "High", 1, 0));
        sys.registerPatient(new Patient("P3", "Mid", 3, 0));
        sys.treatAllWaiting();

        Patient[] sorted = sys.getTreatedSortedByWaitingTime();
        assertTrue(sorted.length == 3, "Expected 3 treated patients.");
        assertTrue(sorted[0].getWaitingTime() >= sorted[1].getWaitingTime()
                        && sorted[1].getWaitingTime() >= sorted[2].getWaitingTime(),
                "Merge.sort output must be sorted descending by waiting time.");

        List<Patient> top1 = sys.getTopLongestWaiting(1);
        assertTrue(top1.size() == 1 && top1.get(0).getId().equals("P1"),
                "P1 (urgency 5) should have the longest waiting time.");
    }

    private static void testScalabilityAndEquivalence() {
        int[] sizes = {100, 500, 1000};
        for (int n : sizes) {
            List<Patient> batch = Arrays.asList(PatientDataset.generateInMemory(n, 42L));
            HospitalReport customReport = HospitalSystem.simulateShiftWithCustomPQ(batch, 3);
            HospitalReport algs4Report = HospitalSystem.simulateShiftWithAlgs4PQ(batch, 3);
            HospitalReport fifoReport = HospitalSystem.simulateShiftWithFIFO(batch, 3);

            assertTrue(customReport.getTotalTreated() == n, "All patients must be treated for N=" + n);
            assertTrue(Math.abs(customReport.getOverallAvgWait() - algs4Report.getOverallAvgWait()) < 1e-9,
                    "CustomMinPQ and algs4 MinPQ must produce identical average waits for N=" + n);
            assertTrue(customReport.getAvgWaitForUrgency(1) < fifoReport.getAvgWaitForUrgency(1),
                    "Critical patients (urgency 1) must wait less in PQ than in FIFO for N=" + n);
        }
    }
}