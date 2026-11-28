import java.util.*;

public class CPURoundRobin {
    public static void main(String[] args) {
        ArrayList<Process> processes = new ArrayList<>();
        Queue<Process> readyQueue = new ArrayDeque<>();

        Process p1 = new Process("p1", 0, 6);
        Process p2 = new Process("p2", 3, 9);
        Process p3 = new Process("p3", 5, 12);

        processes.add(p1);
        processes.add(p2);
        processes.add(p3);

        // checks first the arrival time then if both arrive at the same time, compare them using their process id
        processes.sort(Comparator.<Process>comparingInt(p -> p.arrivalTime).thenComparing(p -> p.id));

        int index = 0; // used to check our processes on which process are we already (avoids duplication)
        int complete = 0; // indicates how many processes is complete
        int currentTime = 0; // acts as our cpu clock
        int timeQuantum = 3; // our time quantum

        while (complete < processes.size()) {
            // adds all processes that will arrive
            while (index < processes.size() && processes.get(index).arrivalTime <= currentTime) {
                readyQueue.add(processes.get(index));
                index++;
            }

            // checks if there is a process in our ready queue
            if (readyQueue.isEmpty()) {

                // so basically if our readyQueue is empty, our current time will jump ahead on the first arrival time
                currentTime = processes.get(index).arrivalTime;
                continue;
            }

            Process currentProcess = readyQueue.poll();

            int runTime = Math.min(timeQuantum, currentProcess.remainingTime);

            currentTime += runTime;
            currentProcess.remainingTime -= runTime;

            while (index < processes.size()
                    && processes.get(index).arrivalTime <= currentTime) {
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

        for (Process p : processes) {
            p.turnaroundTime = p.completionTime - p.arrivalTime;
            p.waitingTime = p.turnaroundTime - p.burstTime;
        }

        int totalWaitingTime = 0;
        int totalTurnaroundTime = 0;
        double averageWaitingTime = 0;
        double averageTurnaroundTime = 0;

        for (Process p : processes) {
            totalTurnaroundTime += p.turnaroundTime;
            totalWaitingTime += p.waitingTime;
        }

        averageTurnaroundTime = (double) totalTurnaroundTime / processes.size();
        averageWaitingTime = (double) totalWaitingTime / processes.size();



    }
}
