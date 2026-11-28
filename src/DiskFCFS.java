/*
Author Name: Tyron James Sia
Algorithm Assigned: Disk Scheduling - First-Come First-Served (FCFS)
*/

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class DiskFCFS {

    // sample
    private static final int SAMPLE_START_HEAD = 50;
    private static final int SAMPLE_LAST_CYLINDER = 199;
    private static final int[] SAMPLE_QUEUE = {
            82, 170, 43, 140, 24, 16, 190, 75, 55, 100, 10, 35, 125, 65, 180, 5, 90, 150, 30, 110
    };

    private static final int MIN_REQUESTS = 1;
    private static final int MAX_REQUESTS = 100;
    private static final int MAX_DISK_CYLINDER = 9999;

    static class SeekRun {
        final List<Integer> visited = new ArrayList<>();
        final List<Integer> stepCosts = new ArrayList<>();
        int totalCost = 0;
        double averageCost = 0;
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        System.out.println("=== FCFS DISK SCHEDULING ===");
        System.out.println("1 - Enter my own values");
        System.out.println("2 - Load sample data");
        int mode = readNumberBetween(in, "Select: ", 1, 2);

        List<Integer> queue = new ArrayList<>();
        int startHead;
        int lastCylinder;

        if (mode == 1) {
            int count = readNumberBetween(in, "Number of requests: ", MIN_REQUESTS, MAX_REQUESTS);
            lastCylinder = readNumberBetween(in, "Highest cylinder number: ", 1, MAX_DISK_CYLINDER);
            startHead = readNumberBetween(in, "Starting head position: ", 0, lastCylinder);

            System.out.println("Enter the requests in arrival order:");
            for (int i = 1; i <= count; i++) {
                queue.add(readNumberBetween(in, "  Request " + i + ": ", 0, lastCylinder));
            }
        } else {
            startHead = SAMPLE_START_HEAD;
            lastCylinder = SAMPLE_LAST_CYLINDER;
            for (int cylinder : SAMPLE_QUEUE) {
                queue.add(cylinder);
            }
            System.out.println("\n--- Sample data loaded ---");
            System.out.println("Requests: " + queue.size());
            System.out.println("Highest cylinder: " + lastCylinder);
            System.out.println("Starting head: " + startHead);
            System.out.println("Queue: " + queue);
        }

        SeekRun run = serveInArrivalOrder(queue, startHead);

        printReport(run);
        printPath(run, lastCylinder);
        in.close();
    }

    // The FCFS algorithm itself: no sorting, just visit each request in the order it arrived.
    // A duplicate request is at the same cylinder as the head, so it costs 0.
    static SeekRun serveInArrivalOrder(List<Integer> queue, int startHead) {
        SeekRun run = new SeekRun();
        int headNow = startHead;
        run.visited.add(headNow);

        for (int target : queue) {
            int distance = Math.abs(target - headNow);

            run.stepCosts.add(distance);
            run.visited.add(target);
            run.totalCost += distance;

            headNow = target;
        }

        run.averageCost = (double) run.totalCost / queue.size();
        return run;
    }

    static void printReport(SeekRun run) {
        System.out.println("\n=== RESULT ===");
        System.out.println("Order of service: " + run.visited);

        System.out.println("\nMovement per step:");
        for (int i = 0; i < run.stepCosts.size(); i++) {
            System.out.println("  " + run.visited.get(i) + " -> " + run.visited.get(i + 1)
                    + " : " + run.stepCosts.get(i));
        }

        System.out.println("\nTotal head movement: " + run.totalCost);
        System.out.printf("Average seek distance: %.2f%n", run.averageCost);
    }

    // Text graph: each step is one row, the * is placed according to the cylinder number.
    static void printPath(SeekRun run, int lastCylinder) {
        int cylindersPerColumn = Math.max(5, (lastCylinder + 39) / 40);

        System.out.println("\n=== HEAD PATH ===");
        for (int step = 0; step < run.visited.size(); step++) {
            int cylinder = run.visited.get(step);
            String padding = " ".repeat(cylinder / cylindersPerColumn);
            System.out.println("Step " + step + " |" + padding + "* " + cylinder);
        }
    }

    static int readNumber(Scanner in, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (in.hasNextInt()) {
                return in.nextInt();
            }
            System.out.println("That is not a whole number. Try again.");
            in.next();
        }
    }

    static int readNumberBetween(Scanner in, String prompt, int low, int high) {
        while (true) {
            int value = readNumber(in, prompt);
            if (value >= low && value <= high) {
                return value;
            }
            System.out.println("Please enter a value from " + low + " to " + high + ".");
        }
    }
}
