/*
Author Name: Carlos Salunga
Algorithm Assigned: CPU - First-Come First-Served (FCFS)
*/

package com.example.osalternativeassessment;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

class CPUFCFSScheduler {

    // One block of the Gantt chart. The label is a process id or "Idle".
    static class Block {
        final String label;
        final int start;
        final int end;

        Block(String label, int start, int end) {
            this.label = label;
            this.start = start;
            this.end = end;
        }
        @Override

        public String toString() {
            return label + " [" + start + "-" + end + "]";
        }
    }

    // One row of the results table (one per process).
    static class Row {
        final String id;
        final int arrivalTime;
        final int burstTime;
        final int startTime;        // first time the process gets the CPU
        final int completionTime;
        final int turnaroundTime;   // completion - arrival
        final int waitingTime;      // turnaround - burst
        final int responseTime;     // first CPU time - arrival

        Row(String id, int arrivalTime, int burstTime, int startTime, int completionTime) {
            this.id = id;
            this.arrivalTime = arrivalTime;
            this.burstTime = burstTime;
            this.startTime = startTime;
            this.completionTime = completionTime;
            this.turnaroundTime = completionTime - arrivalTime;
            this.waitingTime = turnaroundTime - burstTime;
            this.responseTime = startTime - arrivalTime;
        }
    }

    // Holds everything the UI needs to display (Gantt chart, table, averages, utilization, throughput).
    static class Result {
        final List<Block> gantt;                // includes Idle blocks
        final List<Row> rows;                   // ordered by PID
        final int totalTime;
        final double averageWaitingTime;
        final double averageTurnaroundTime;
        final double averageResponseTime;
        final double cpuUtilization;            // busy time / total time x 100
        final double throughput;                // processes / total time

        Result(List<Block> gantt, List<Row> rows, int totalTime, double averageWaitingTime,
               double averageTurnaroundTime, double averageResponseTime,
               double cpuUtilization, double throughput) {
            this.gantt = gantt;
            this.rows = rows;
            this.totalTime = totalTime;
            this.averageWaitingTime = averageWaitingTime;
            this.averageTurnaroundTime = averageTurnaroundTime;
            this.averageResponseTime = averageResponseTime;
            this.cpuUtilization = cpuUtilization;
            this.throughput = throughput;
        }
    }

    // Runs FCFS (non-preemptive). Time starts at 0 and context switch time is 0.
    // Throws IllegalArgumentException with a clear message on invalid input (the UI shows it to the user).
    static Result schedule(List<Process> processes) {
        validate(processes);

        // Sort a copy by arrival time, then by lower PID, so the caller's list is not changed.
        List<Process> queue = new ArrayList<>(processes);
        queue.sort((a, b) -> {
            if (a.arrivalTime != b.arrivalTime) {
                return Integer.compare(a.arrivalTime, b.arrivalTime);
            }
            return comparePid(a.id, b.id);
        });

        List<Block> gantt = new ArrayList<>();
        List<Row> rows = new ArrayList<>();

        int currentTime = 0;
        int busyTime = 0;
        double totalWaiting = 0;
        double totalTurnaround = 0;
        double totalResponse = 0;

        // FCFS: serve processes strictly in arrival order.
        // If nobody has arrived yet, the CPU is idle until the next process arrives.
        for (Process p : queue) {
            if (currentTime < p.arrivalTime) {
                gantt.add(new Block("Idle", currentTime, p.arrivalTime));
                currentTime = p.arrivalTime;
            }

            int start = currentTime;
            int end = start + p.burstTime;

            gantt.add(new Block(p.id, start, end));
            Row row = new Row(p.id, p.arrivalTime, p.burstTime, start, end);
            rows.add(row);

            totalWaiting += row.waitingTime;
            totalTurnaround += row.turnaroundTime;
            totalResponse += row.responseTime;

            busyTime += p.burstTime;
            currentTime = end;
        }

        // The results table is easier to read ordered by PID.
        rows.sort((a, b) -> comparePid(a.id, b.id));

        int n = processes.size();
        double utilization = (double) busyTime / currentTime * 100;
        double throughput = (double) n / currentTime;
        return new Result(gantt, rows, currentTime, totalWaiting / n, totalTurnaround / n,
                totalResponse / n, utilization, throughput);
    }

    // Compares ids like "P1", "P2", "P10" by the number inside, so P2 comes before P10.
    // If an id has no number, it falls back to normal string comparison.
    private static int comparePid(String a, String b) {
        String numA = a.replaceAll("\\D", "");
        String numB = b.replaceAll("\\D", "");
        if (!numA.isEmpty() && !numB.isEmpty() && numA.length() < 10 && numB.length() < 10) {
            int result = Integer.compare(Integer.parseInt(numA), Integer.parseInt(numB));
            if (result != 0) {
                return result;
            }
        }
        return a.compareTo(b);
    }

    private static void validate(List<Process> processes) {
        if (processes == null || processes.isEmpty()) {
            throw new IllegalArgumentException("Please enter at least one process.");
        }

        Set<String> seen = new HashSet<>();
        for (Process p : processes) {
            if (p.id == null || p.id.trim().isEmpty()) {
                throw new IllegalArgumentException("Process ID cannot be empty.");
            }
            if (!seen.add(p.id)) {
                throw new IllegalArgumentException("Duplicate process ID: " + p.id + ".");
            }
            if (p.arrivalTime < 0) {
                throw new IllegalArgumentException("Arrival time cannot be negative (" + p.id + ").");
            }
            if (p.burstTime <= 0) {
                throw new IllegalArgumentException("Burst time must be greater than 0 (" + p.id + ").");
            }
        }
    }

    // Quick console test only. Delete or ignore once the GUI is hooked up.
    public static void main(String[] args) {
        List<Process> processes = List.of(
                new Process("P1", 0, 5),
                new Process("P2", 1, 3),
                new Process("P3", 2, 8),
                new Process("P4", 20, 2));   // arrives after the CPU is free, so there is idle time
        Result r = schedule(processes);

        System.out.println("Gantt chart : " + r.gantt);   // expected P1 [0-5] P2 [5-8] P3 [8-16] Idle [16-20] P4 [20-22]
        System.out.println("PID  AT  BT  ST  CT  TAT  WT  RT");
        for (Row row : r.rows) {
            System.out.printf("%-4s %-3d %-3d %-3d %-3d %-4d %-3d %-3d%n", row.id, row.arrivalTime, row.burstTime,
                    row.startTime, row.completionTime, row.turnaroundTime, row.waitingTime, row.responseTime);
        }
        System.out.println("Total time  : " + r.totalTime);   // expected 22
        System.out.printf("Average WT  : %.2f%n", r.averageWaitingTime);       // expected 2.50
        System.out.printf("Average TAT : %.2f%n", r.averageTurnaroundTime);    // expected 7.00
        System.out.printf("Average RT  : %.2f%n", r.averageResponseTime);      // expected 2.50
        System.out.printf("CPU Util.   : %.2f%%%n", r.cpuUtilization);         // expected 81.82
        System.out.printf("Throughput  : %.4f%n", r.throughput);               // expected 0.1818
    }
}