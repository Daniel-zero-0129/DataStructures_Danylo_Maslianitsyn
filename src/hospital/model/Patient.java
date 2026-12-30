package hospital.model;

public class Patient implements Comparable<Patient> {
    private final String id;
    private final String name;
    private final int urgency;
    private final int arrivalTime;
    private int treatmentStartTime;
    private PatientStatus status;

    public Patient(String id, String name, int urgency, int arrivalTime) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient ID cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient name cannot be empty.");
        }
        if (urgency < 1 || urgency > 5) {
            throw new IllegalArgumentException("Urgency level must be between 1 (critical) and 5 (non-urgent).");
        }
        if (arrivalTime < 0) {
            throw new IllegalArgumentException("Arrival time cannot be negative.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.urgency = urgency;
        this.arrivalTime = arrivalTime;
        this.treatmentStartTime = -1;
        this.status = PatientStatus.WAITING;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getUrgency() {
        return urgency;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public int getTreatmentStartTime() {
        return treatmentStartTime;
    }

    public PatientStatus getStatus() {
        return status;
    }

    public void markTreated(int currentTime) {
        this.treatmentStartTime = Math.max(currentTime, this.arrivalTime);
        this.status = PatientStatus.TREATED;
    }

    public int getWaitingTime() {
        if (status != PatientStatus.TREATED) {
            return 0;
        }
        return treatmentStartTime - arrivalTime;
    }

    public Patient copy() {
        return new Patient(id, name, urgency, arrivalTime);
    }

    public String toCsvRow() {
        return id + "," + name + "," + urgency + "," + arrivalTime;
    }

    @Override
    public int compareTo(Patient other) {
        int waitCmp = Integer.compare(other.getWaitingTime(), this.getWaitingTime());
        if (waitCmp != 0) {
            return waitCmp;
        }
        return Integer.compare(this.urgency, other.urgency);
    }

    @Override
    public String toString() {
        String base = String.format("[%s] %-20s | Urgency: %d | Arrived: %3d min | Status: %-7s",
                id, name, urgency, arrivalTime, status);
        if (status == PatientStatus.TREATED) {
            return base + String.format(" | Treated at: %3d min | Wait: %3d min",
                    treatmentStartTime, getWaitingTime());
        }
        return base;
    }
}