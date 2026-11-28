/*
Author Name: Tyron James Sia
Algorithm Assigned: Disk Scheduling - First-Come First-Served (FCFS)
*/

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class DiskFCFS {

    // sample
    private static final int SAMPLE_START_HEAD = 50;
    private static final int SAMPLE_DISK_SIZE = 200; // cylinders 0..199
    private static final int[] SAMPLE_QUEUE = {
            82, 170, 43, 140, 24, 16, 190, 75, 55, 100, 10, 35, 125, 65, 180, 5, 90, 150, 30, 110
    };

    private static final int MIN_REQUESTS = 1;
    private static final int MAX_REQUESTS = 100;
    private static final int MAX_DISK_CYLINDER = 9999;

    public static class Result {
        public final List<Integer> seekSequence = new ArrayList<>();
        public final List<Integer> stepMovements = new ArrayList<>();
        public int totalHeadMovement = 0;
        public double averageSeekDistance = 0;
    }

    public static Result schedule(List<Integer> requests, int initialHead, int diskSize) {
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("There must be at least one request.");
        }
        if (diskSize < 1) {
            throw new IllegalArgumentException("Disk size must be at least 1.");
        }
        if (initialHead < 0 || initialHead >= diskSize) {
            throw new IllegalArgumentException("Initial head must be from 0 to " + (diskSize - 1) + ".");
        }
        for (int cylinder : requests) {
            if (cylinder < 0 || cylinder >= diskSize) {
                throw new IllegalArgumentException(
                        "Request " + cylinder + " is outside 0 to " + (diskSize - 1) + ".");
            }
        }

        Result result = new Result();
        int headNow = initialHead;
        result.seekSequence.add(headNow);

        for (int target : requests) {
            int distance = Math.abs(target - headNow);

            result.stepMovements.add(distance);
            result.seekSequence.add(target);
            result.totalHeadMovement += distance;

            headNow = target;
        }

        result.averageSeekDistance = (double) result.totalHeadMovement / requests.size();
        return result;
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        System.out.println("=== FCFS DISK SCHEDULING ===");
        System.out.println("1 - Enter my own values");
        System.out.println("2 - Load sample data");
        int mode = readNumberBetween(in, "Select: ", 1, 2);

        List<Integer> queue = new ArrayList<>();
        int startHead;
        int diskSize;

        if (mode == 1) {
            int count = readNumberBetween(in, "Number of requests: ", MIN_REQUESTS, MAX_REQUESTS);
            int lastCylinder = readNumberBetween(in, "Highest cylinder number: ", 1, MAX_DISK_CYLINDER);
            diskSize = lastCylinder + 1;
            startHead = readNumberBetween(in, "Starting head position: ", 0, lastCylinder);

            System.out.println("Enter the requests in arrival order:");
            for (int i = 1; i <= count; i++) {
                queue.add(readNumberBetween(in, "  Request " + i + ": ", 0, lastCylinder));
            }
        } else {
            startHead = SAMPLE_START_HEAD;
            diskSize = SAMPLE_DISK_SIZE;
            for (int cylinder : SAMPLE_QUEUE) {
                queue.add(cylinder);
            }
            System.out.println("\n--- Sample data loaded ---");
            System.out.println("Requests: " + queue.size());
            System.out.println("Highest cylinder: " + (diskSize - 1));
            System.out.println("Starting head: " + startHead);
            System.out.println("Queue: " + queue);
        }

        // instantiate
        Result r = schedule(queue, startHead, diskSize);

        // results
        printReport(r);
        printPath(r, diskSize - 1);
        in.close();
    }

    static void printReport(Result r) {
        System.out.println("\n=== RESULT ===");
        System.out.println("Seek sequence: " + r.seekSequence);

        System.out.println("\nMovement per step:");
        for (int i = 0; i < r.stepMovements.size(); i++) {
            System.out.println("  " + r.seekSequence.get(i) + " -> " + r.seekSequence.get(i + 1)
                    + " : " + r.stepMovements.get(i));
        }

        System.out.println("\nTotal head movement: " + r.totalHeadMovement);
        System.out.printf("Average seek distance: %.2f%n", r.averageSeekDistance);
    }

    static void printPath(Result r, int lastCylinder) {
        int cylindersPerColumn = Math.max(5, (lastCylinder + 39) / 40);

        System.out.println("\n=== HEAD PATH ===");
        for (int step = 0; step < r.seekSequence.size(); step++) {
            int cylinder = r.seekSequence.get(step);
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
