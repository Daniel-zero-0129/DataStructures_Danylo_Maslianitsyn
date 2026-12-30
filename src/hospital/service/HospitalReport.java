package hospital.service;

import hospital.model.Patient;

import java.util.List;

public class HospitalReport {
    private final String policyName;
    private final int totalTreated;
    private final double overallAvgWait;
    private final int overallMaxWait;
    private final int[] countByUrgency = new int[6];
    private final double[] avgWaitByUrgency = new double[6];
    private final int[] maxWaitByUrgency = new int[6];

    public HospitalReport(String policyName, List<Patient> treatedPatients) {
        this.policyName = policyName;
        this.totalTreated = treatedPatients.size();

        long totalWait = 0;
        int maxWait = 0;
        long[] sumByUrgency = new long[6];

        for (Patient p : treatedPatients) {
            int u = p.getUrgency();
            int w = p.getWaitingTime();
            countByUrgency[u]++;
            sumByUrgency[u] += w;
            if (w > maxWaitByUrgency[u]) {
                maxWaitByUrgency[u] = w;
            }
            totalWait += w;
            if (w > maxWait) {
                maxWait = w;
            }
        }

        this.overallAvgWait = totalTreated == 0 ? 0.0 : (double) totalWait / totalTreated;
        this.overallMaxWait = maxWait;

        for (int u = 1; u <= 5; u++) {
            avgWaitByUrgency[u] = countByUrgency[u] == 0 ? 0.0 : (double) sumByUrgency[u] / countByUrgency[u];
        }
    }

    public String getPolicyName() {
        return policyName;
    }

    public int getTotalTreated() {
        return totalTreated;
    }

    public double getOverallAvgWait() {
        return overallAvgWait;
    }

    public int getOverallMaxWait() {
        return overallMaxWait;
    }

    public int getCountForUrgency(int urgency) {
        return countByUrgency[urgency];
    }

    public double getAvgWaitForUrgency(int urgency) {
        return avgWaitByUrgency[urgency];
    }

    public int getMaxWaitForUrgency(int urgency) {
        return maxWaitByUrgency[urgency];
    }

    public String formatTable() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Report: ").append(policyName).append(" ===\n");
        sb.append(String.format("Total treated: %d | Overall Avg Wait: %.2f min | Overall Max Wait: %d min%n",
                totalTreated, overallAvgWait, overallMaxWait));
        sb.append("+---------+-------+---------------+---------------+\n");
        sb.append("| Urgency | Count | Avg Wait (min)| Max Wait (min)|\n");
        sb.append("+---------+-------+---------------+---------------+\n");
        for (int u = 1; u <= 5; u++) {
            sb.append(String.format("|    %d    | %5d | %13.2f | %13d |%n",
                    u, countByUrgency[u], avgWaitByUrgency[u], maxWaitByUrgency[u]));
        }
        sb.append("+---------+-------+---------------+---------------+\n");
        return sb.toString();
    }
}