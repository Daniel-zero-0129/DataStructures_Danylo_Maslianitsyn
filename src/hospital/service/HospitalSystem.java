package hospital.service;

import edu.princeton.cs.algs4.MaxPQ;
import edu.princeton.cs.algs4.Merge;
import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.Queue;
import edu.princeton.cs.algs4.SeparateChainingHashST;
import hospital.model.Patient;
import hospital.model.PatientPriorityComparator;
import hospital.structures.CustomMinPQ;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class HospitalSystem {
    public static final int DEFAULT_TREATMENT_DURATION = 3;

    private final PatientPriorityComparator priorityComparator;
    private final CustomMinPQ<Patient> waitingQueue;
    private final SeparateChainingHashST<String, Patient> patientIndex;
    private final Queue<Patient> treatedLog;
    private int currentTime;
    private final int treatmentDuration;

    public HospitalSystem() {
        this(DEFAULT_TREATMENT_DURATION);
    }

    public HospitalSystem(int treatmentDuration) {
        this.priorityComparator = new PatientPriorityComparator();
        this.waitingQueue = new CustomMinPQ<>(priorityComparator);
        this.patientIndex = new SeparateChainingHashST<>();
        this.treatedLog = new Queue<>();
        this.currentTime = 0;
        this.treatmentDuration = treatmentDuration;
    }

    public void registerPatient(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient cannot be null.");
        }
        if (patientIndex.contains(patient.getId())) {
            throw new IllegalArgumentException("Duplicate patient ID: " + patient.getId());
        }
        patientIndex.put(patient.getId(), patient);
        waitingQueue.insert(patient);
    }

    public int loadPatients(List<Patient> patients) {
        int added = 0;
        for (Patient p : patients) {
            if (!patientIndex.contains(p.getId())) {
                registerPatient(p.copy());
                added++;
            }
        }
        return added;
    }

    public Patient treatNextPatient() {
        if (waitingQueue.isEmpty()) {
            return null;
        }
        Patient next = waitingQueue.delMin();
        if (currentTime < next.getArrivalTime()) {
            currentTime = next.getArrivalTime();
        }
        next.markTreated(currentTime);
        currentTime += treatmentDuration;
        treatedLog.enqueue(next);
        return next;
    }

    public int treatAllWaiting() {
        int count = 0;
        while (!waitingQueue.isEmpty()) {
            treatNextPatient();
            count++;
        }
        return count;
    }

    public Patient findPatientById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        return patientIndex.get(id.trim());
    }

    public int getWaitingCount() {
        return waitingQueue.size();
    }

    public int getTreatedCount() {
        return treatedLog.size();
    }

    public int getTotalRegistered() {
        return patientIndex.size();
    }

    public int getCurrentTime() {
        return currentTime;
    }

    public List<Patient> getWaitingListInPriorityOrder() {
        MinPQ<Patient> sorter = new MinPQ<>(priorityComparator);
        for (Patient p : waitingQueue.toList()) {
            sorter.insert(p);
        }
        List<Patient> ordered = new ArrayList<>(sorter.size());
        while (!sorter.isEmpty()) {
            ordered.add(sorter.delMin());
        }
        return ordered;
    }

    public List<Patient> getTreatedPatients() {
        List<Patient> result = new ArrayList<>(treatedLog.size());
        for (Patient p : treatedLog) {
            result.add(p);
        }
        return result;
    }

    public Patient[] getTreatedSortedByWaitingTime() {
        List<Patient> list = getTreatedPatients();
        Patient[] arr = list.toArray(new Patient[0]);
        Merge.sort(arr);
        return arr;
    }

    public List<Patient> getTopLongestWaiting(int k) {
        MaxPQ<Patient> maxPQ = new MaxPQ<>(Comparator.comparingInt(Patient::getWaitingTime));
        for (Patient p : treatedLog) {
            maxPQ.insert(p);
        }
        List<Patient> top = new ArrayList<>();
        int limit = Math.min(k, maxPQ.size());
        for (int i = 0; i < limit; i++) {
            top.add(maxPQ.delMax());
        }
        return top;
    }

    public HospitalReport generateReport() {
        return new HospitalReport("Active Priority Queue Shift", getTreatedPatients());
    }

    public static HospitalReport simulateShiftWithCustomPQ(List<Patient> stream, int treatmentDuration) {
        Patient[] incoming = prepareSortedCopies(stream);
        CustomMinPQ<Patient> pq = new CustomMinPQ<>(new PatientPriorityComparator());
        List<Patient> treated = new ArrayList<>(incoming.length);

        int idx = 0;
        int clock = 0;
        while (idx < incoming.length || !pq.isEmpty()) {
            if (pq.isEmpty() && clock < incoming[idx].getArrivalTime()) {
                clock = incoming[idx].getArrivalTime();
            }
            while (idx < incoming.length && incoming[idx].getArrivalTime() <= clock) {
                pq.insert(incoming[idx++]);
            }
            Patient p = pq.delMin();
            p.markTreated(clock);
            clock += treatmentDuration;
            treated.add(p);
        }
        return new HospitalReport("Priority Queue (CustomMinPQ)", treated);
    }

    public static HospitalReport simulateShiftWithAlgs4PQ(List<Patient> stream, int treatmentDuration) {
        Patient[] incoming = prepareSortedCopies(stream);
        MinPQ<Patient> pq = new MinPQ<>(new PatientPriorityComparator());
        List<Patient> treated = new ArrayList<>(incoming.length);

        int idx = 0;
        int clock = 0;
        while (idx < incoming.length || !pq.isEmpty()) {
            if (pq.isEmpty() && clock < incoming[idx].getArrivalTime()) {
                clock = incoming[idx].getArrivalTime();
            }
            while (idx < incoming.length && incoming[idx].getArrivalTime() <= clock) {
                pq.insert(incoming[idx++]);
            }
            Patient p = pq.delMin();
            p.markTreated(clock);
            clock += treatmentDuration;
            treated.add(p);
        }
        return new HospitalReport("Priority Queue (algs4 MinPQ)", treated);
    }

    public static HospitalReport simulateShiftWithFIFO(List<Patient> stream, int treatmentDuration) {
        Patient[] incoming = prepareSortedCopies(stream);
        Queue<Patient> fifo = new Queue<>();
        List<Patient> treated = new ArrayList<>(incoming.length);

        int idx = 0;
        int clock = 0;
        while (idx < incoming.length || !fifo.isEmpty()) {
            if (fifo.isEmpty() && clock < incoming[idx].getArrivalTime()) {
                clock = incoming[idx].getArrivalTime();
            }
            while (idx < incoming.length && incoming[idx].getArrivalTime() <= clock) {
                fifo.enqueue(incoming[idx++]);
            }
            Patient p = fifo.dequeue();
            p.markTreated(clock);
            clock += treatmentDuration;
            treated.add(p);
        }
        return new HospitalReport("Ordinary FIFO Queue (algs4 Queue)", treated);
    }

    private static Patient[] prepareSortedCopies(List<Patient> stream) {
        Patient[] copies = new Patient[stream.size()];
        for (int i = 0; i < stream.size(); i++) {
            copies[i] = stream.get(i).copy();
        }
        Arrays.sort(copies, Comparator.comparingInt(Patient::getArrivalTime));
        return copies;
    }
}