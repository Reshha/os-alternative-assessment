/*
Author Name: Lowell Asher Leal
Algorithm Assigned: CPU - Round Robin
*/

package com.example.osalternativeassessment;

import java.util.*;

public class CPURoundRobinScheduler {
    private int timeQuantum = 0;
    private final List<Process> processes = new ArrayList<>();
    private final List<ExecutionSlice> executionSlices = new ArrayList<>();
    private int totalElapsedTime = 0;

    public void addProcess(Process process) {
        processes.add(process);

        // sort by arrival time and then by id
        processes.sort(Comparator.<Process>comparingInt(p -> p.arrivalTime).thenComparing(p -> p.id));
    }

    public CPURoundRobinScheduler(int timeQuantum) {
        if (timeQuantum <= 0) {
            throw new IllegalArgumentException("Time quantum must be greater than 0");
        }
        this.timeQuantum = timeQuantum;
    }

    public List<Process> run() {
        executionSlices.clear();
        for (Process p : processes) {
            p.remainingTime = p.burstTime;
        }
        Queue<Process> readyQueue = new ArrayDeque<>();
        int index = 0; // used to check our processes on which process are we already (avoids duplication)
        int complete = 0; // indicates how many processes is complete
        int currentTime = 0; // acts as our cpu clock

        while (complete < processes.size()) {
            // adds all processes that will arrive
            while (index < processes.size() && processes.get(index).arrivalTime <= currentTime) {
                readyQueue.add(processes.get(index));
                index++;
            }

            // checks if there is a process in our ready queue
            if (readyQueue.isEmpty()) {
                int nextArrivalTime = processes.get(index).arrivalTime;
                executionSlices.add(new ExecutionSlice("Idle", currentTime, nextArrivalTime));
                currentTime = nextArrivalTime;
                continue;
            }

            Process currentProcess = readyQueue.poll();
            if (currentProcess.remainingTime == currentProcess.burstTime) {
                currentProcess.responseTime = currentTime - currentProcess.arrivalTime;
            }

            int runTime = Math.min(timeQuantum, currentProcess.remainingTime);

            int startTime = currentTime;
            currentTime += runTime;
            currentProcess.remainingTime -= runTime;
            executionSlices.add(new ExecutionSlice(currentProcess.id, startTime, currentTime));

            while (index < processes.size() && processes.get(index).arrivalTime <= currentTime) {
                readyQueue.add(processes.get(index));
                index++;
            }

            if (currentProcess.remainingTime > 0) {
                readyQueue.add(currentProcess);
            } else {
                currentProcess.completionTime = currentTime;
                complete++;
            }
        }

        totalElapsedTime = currentTime;

        for (Process p : processes) {
            p.turnaroundTime = p.completionTime - p.arrivalTime;
            p.waitingTime = p.turnaroundTime - p.burstTime;
        }

        return new ArrayList<>(processes);
    }

    public List<ExecutionSlice> getExecutionSlices() {
        return new ArrayList<>(executionSlices);
    }

    public static final class ExecutionSlice {
        private final String processId;
        private final int startTime;
        private final int endTime;

        private ExecutionSlice(String processId, int startTime, int endTime) {
            this.processId = processId;
            this.startTime = startTime;
            this.endTime = endTime;
        }

        public String getProcessId() {
            return processId;
        }

        public int getStartTime() {
            return startTime;
        }

        public int getEndTime() {
            return endTime;
        }
    }

    public int totalWaitingTime() {
        int result = 0;

        run();

        for (Process p : processes) {
            result += p.waitingTime;
        }

        return result;
    }

    public int totalTurnaroundTime() {
        int result = 0;

        run();

        for (Process p : processes) {
            result += p.turnaroundTime;
        }

        return result;
    }

    public int totalResponseTime() {
        int result = 0;

        run();

        for (Process p : processes) {
            result += p.responseTime;
        }

        return result;
    }

    public double getAverageResponseTime() {
        return processes.isEmpty() ? 0 : (double) totalResponseTime() / processes.size();
    }

    public double getAverageWaitingTime() {
        return processes.isEmpty() ? 0 : (double) totalWaitingTime() / processes.size();
    }

    public double getAverageTurnaroundTime() {
        return processes.isEmpty() ? 0 : (double) totalTurnaroundTime() / processes.size();
    }


    public double getCpuUtilization() {
        run();
        int busyTime = 0;
        for (Process p : processes) {
            busyTime += p.burstTime;
        }

        return totalElapsedTime == 0 ? 0 : (double) busyTime / totalElapsedTime * 100;
    }

    public double getThroughput() {
        run();
        return totalElapsedTime == 0 ? 0 : (double) processes.size() / totalElapsedTime;
    }

    public static void main(String[] args) {

        CPURoundRobinScheduler cpuRoundRobin = new CPURoundRobinScheduler(4);

        // plinug ung arguments
        cpuRoundRobin.addProcess(new Process("p1", 0, 8));
        cpuRoundRobin.addProcess(new Process("p2", 0, 5));
        cpuRoundRobin.addProcess(new Process("p3", 1, 3));
        cpuRoundRobin.addProcess(new Process("p4", 2, 6));
        cpuRoundRobin.addProcess(new Process("p5", 3, 4));
        cpuRoundRobin.addProcess(new Process("p6", 4, 7));
        cpuRoundRobin.addProcess(new Process("p7", 5, 2));
        cpuRoundRobin.addProcess(new Process("p8", 6, 5));
        cpuRoundRobin.addProcess(new Process("p9", 7, 3));
        cpuRoundRobin.addProcess(new Process("p10", 8, 6));

        // run
        List<Process> result = cpuRoundRobin.run();
    }
}