/*
Author Name: Tyron James Sia
Algorithm Assigned: Disk Scheduling - First-Come First-Served (FCFS)
*/

package com.example.osalternativeassessment;

import java.util.ArrayList;
import java.util.List;

class DiskFCFSScheduler {

    // Holds everything the UI needs to display (seek sequence, per-step movement, totals, path points).
    static class Result {
        final int initialHead;
        final List<Integer> seekSequence;      // order of service
        final List<Integer> stepMovements;     // head movement for each step
        final List<Integer> path;              // head positions, starting at initialHead (for the graph)
        final int totalHeadMovement;
        final double averageSeekDistance;

        Result(int initialHead, List<Integer> seekSequence, List<Integer> stepMovements,
               List<Integer> path, int totalHeadMovement, double averageSeekDistance) {
            this.initialHead = initialHead;
            this.seekSequence = seekSequence;
            this.stepMovements = stepMovements;
            this.path = path;
            this.totalHeadMovement = totalHeadMovement;
            this.averageSeekDistance = averageSeekDistance;
        }
    }

    // Runs FCFS. Cylinders run from 0 to diskSize - 1.
    // Throws IllegalArgumentException with a clear message on invalid input (the UI shows it to the user).
    static Result schedule(List<Integer> requests, int initialHead, int diskSize) {
        validate(requests, initialHead, diskSize);

        List<Integer> seekSequence = new ArrayList<>();
        List<Integer> stepMovements = new ArrayList<>();
        List<Integer> path = new ArrayList<>();

        int currentHead = initialHead;
        int totalMovement = 0;
        path.add(currentHead);

        // FCFS: serve requests strictly in arrival order.
        // Duplicate requests are served consecutively, so they simply produce a movement of 0.
        for (int cylinder : requests) {
            int movement = Math.abs(cylinder - currentHead);

            seekSequence.add(cylinder);
            stepMovements.add(movement);
            path.add(cylinder);

            totalMovement += movement;
            currentHead = cylinder;
        }

        double averageSeek = (double) totalMovement / requests.size();
        return new Result(initialHead, seekSequence, stepMovements, path, totalMovement, averageSeek);
    }

    private static void validate(List<Integer> requests, int initialHead, int diskSize) {
        if (diskSize <= 0) {
            throw new IllegalArgumentException("Disk size must be a positive number.");
        }
        if (initialHead < 0 || initialHead >= diskSize) {
            throw new IllegalArgumentException(
                    "Initial head position must be between 0 and " + (diskSize - 1) + ".");
        }
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("Request queue must contain at least one cylinder number.");
        }
        for (int cylinder : requests) {
            if (cylinder < 0 || cylinder >= diskSize) {
                throw new IllegalArgumentException(
                        "Cylinder " + cylinder + " is out of range (0 to " + (diskSize - 1) + ").");
            }
        }
    }

    // sample lng
    public static void main(String[] args) {
        // arguments
        List<Integer> requests = List.of(
                98, 183, 37, 122, 14, 124, 65, 67, 45, 99,
                150, 30, 15, 190, 85, 110, 75, 160, 10, 130);

        // instantiate
        Result r = schedule(requests, 53, 200);

        // results
        System.out.println("Seek sequence : " + r.seekSequence);
        System.out.println("Step movement : " + r.stepMovements);
        System.out.println("Total movement: " + r.totalHeadMovement);
        System.out.printf("Average seek  : %.2f%n", r.averageSeekDistance);
    }
}