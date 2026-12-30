package hospital.model;

import java.util.Comparator;

public class PatientPriorityComparator implements Comparator<Patient> {
    @Override
    public int compare(Patient a, Patient b) {
        int urgencyCmp = Integer.compare(a.getUrgency(), b.getUrgency());
        if (urgencyCmp != 0) {
            return urgencyCmp;
        }
        int arrivalCmp = Integer.compare(a.getArrivalTime(), b.getArrivalTime());
        if (arrivalCmp != 0) {
            return arrivalCmp;
        }
        return a.getId().compareTo(b.getId());
    }
}