// /*
// Author name: Dale Justin Jimenez
// Algorithm Assigned: Disk - SCAN
// */

// import java.util.*;

// public class DiskSCAN {

//     public static void main(String[] args) {

//         Scanner input = new Scanner(System.in);

//         System.out.println("= SCAN DISK SCHEDULING =");
//         System.out.println("[1] Manual Input");
//         System.out.println("[2] Use Example Set");

//         int choice = getValidRange(input, "Choose an option: ", 1, 2);

//         int n;
//         int maxCylinder;
//         int head;
//         int[] requests;
//         String direction;

//         if (choice == 1) {

// //current min request is 20
//         n = getValidRange(input,"Enter number of requests: ", 20, 100);

//         if (n < 1) {
//             System.out.println("Invalid number of requests.");
//             return;
//         }

//         requests = new int[n];

//         maxCylinder = getValidRange(input, "Enter maximum cylinder: ", 1, 199);

//         head = getValidRange(input, "Enter initial head position: ", 0, maxCylinder);

//         System.out.println("Enter request queue:");
//         for (int i = 0; i < n; i++) { requests[i] = getValidRange(input, "Enter request " + (i + 1) + ": ", 0, maxCylinder);}

//         direction = getDirection(input);

//         for (int request : requests) {
//             if (request < 0 || request > maxCylinder) {
//                 System.out.println("Invalid request: " + request);
//                 return;
//             }
//         }

//     } else {
//             // EXAMPLE SET
//             n = 20;
//             maxCylinder = 199;
//             head = 50;

//             requests = new int[] { 82, 170, 43, 140, 24, 16, 190, 75, 55, 100, 10, 35, 125, 65, 180, 5, 90, 150, 30, 110
//             };

//             direction = "UP";

//             System.out.println("\n= USING EXAMPLE SET =");
//             System.out.println("Number of Requests: " + n);
//             System.out.println("Maximum Cylinder: " + maxCylinder);
//             System.out.println("Initial Head Position: " + head);
//             System.out.println("Direction: " + direction);
//             System.out.println("Request Queue: " + Arrays.toString(requests));
//         }

//         // sort requests
//         Arrays.sort(requests);

//         int totalMovement = 0;
//         int currentHead = head;

//         ArrayList<Integer> sequence = new ArrayList<>();
//         ArrayList<Integer> movements = new ArrayList<>();

//         sequence.add(head);

//         // direction = UP
//         if (direction.equals("UP")) {

//             for (int request : requests) {
//                 if (request >= head) {

//                     int movement = Math.abs(
//                         currentHead - request
//                     );

//                     movements.add(movement);
//                     totalMovement += movement;

//                     currentHead = request;
//                     sequence.add(request);
//                 }
//             }

//             // move to disk's maximum cylinder
//             if (currentHead != maxCylinder) {

//                 int movement = maxCylinder - currentHead;

//                 movements.add(movement);
//                 totalMovement += movement;

//                 currentHead = maxCylinder;
//                 sequence.add(maxCylinder);
//             }

//             // reverse direction
//             for (int i = requests.length - 1; i >= 0; i--) {

//                 if (requests[i] < head) {

//                     int movement = Math.abs(
//                         currentHead - requests[i]
//                     );

//                     movements.add(movement);
//                     totalMovement += movement;

//                     currentHead = requests[i];
//                     sequence.add(requests[i]);
//                 }
//             }
//         }

//         // direction = DOWN
//         else {

//             for (int i = requests.length - 1; i >= 0; i--) {

//                 if (requests[i] <= head) {

//                     int movement = Math.abs(
//                         currentHead - requests[i]
//                     );

//                     movements.add(movement);
//                     totalMovement += movement;

//                     currentHead = requests[i];
//                     sequence.add(requests[i]);
//                 }
//             }

//             // Move to disk's minimum cylinder
//             if (currentHead != 0) {

//                 int movement = currentHead;

//                 movements.add(movement);
//                 totalMovement += movement;

//                 currentHead = 0;
//                 sequence.add(0);
//             }

//             // reverse
//             for (int request : requests) {

//                 if (request > head) {

//                     int movement = Math.abs(
//                         currentHead - request
//                     );

//                     movements.add(movement);
//                     totalMovement += movement;

//                     currentHead = request;
//                     sequence.add(request);
//                 }
//             }
//         }

//         // output
//         System.out.println("\n= SCAN DISK SCHEDULING =");

//         System.out.println("\nSeek Sequence:");
//         System.out.println(sequence);
//         System.out.println("\nHead Movement:");

//         for (int i = 0; i < movements.size(); i++) {

//             System.out.println(
//                 sequence.get(i) + " -> " +
//                 sequence.get(i + 1) + " = " +
//                 movements.get(i)
//             );
//         }

//         double averageSeek =
//             (double) totalMovement / n;

//         System.out.println("\nTotal Head Movement: "
//             + totalMovement);

//         System.out.printf(
//             "Average Seek Distance: %.2f%n",
//             averageSeek
//         );

//         displayGraph(sequence);
//         input.close();
//     }


//     // error checking
//     public static int getInteger(Scanner input, String message) {

//         while (true) {

//             System.out.print(message);

//             if (input.hasNextInt()) {
//                 return input.nextInt();
//             } 
//             else {
//                 System.out.println("Invalid input! Please enter an integer.");
//                 input.next();
//             }
//         }
//     }

//     public static int getValidRange(Scanner input, String message, int min, int max) {
//             while (true) {

//                 int number = getInteger(input, message);

//                 if (number >= min && number <= max) {
//                     return number;
//                 }

//                 System.out.println(
//                     "Invalid input! Enter a value between "
//                     + min + " and " + max + "."
//                 );
//             }
//         }

//     public static String getDirection(Scanner input) {

//         while (true) {

//             System.out.print("Enter direction (UP/DOWN): ");

//             String direction = input.next().toUpperCase();

//             if (direction.equals("UP") || direction.equals("DOWN")) {
//                 return direction;
//             }

//             System.out.println(
//                 "Invalid direction! Enter UP or DOWN."
//             );
//         }
//     }

//     // graph display
//    public static void displayGraph(ArrayList<Integer> sequence) {

//         System.out.println("\n= HEAD MOVEMENT GRAPH =");
//         for (int i = 0; i < sequence.size(); i++) {
//             System.out.print("Step " + i + " | ");

//             for (int j = 0; j < sequence.get(i); j += 5) {
//                 System.out.print(" ");
//             }
//             System.out.println("* " + sequence.get(i));
//         }
//     }
// }




/*
Author name: Dale Justin Jimenez
Algorithm Assigned: Disk - SCAN
*/

import java.util.*;

public class DiskSCAN {

    // sample data
    private static final int SAMPLE_HEAD = 50;
    private static final int SAMPLE_MAX_CYLINDER = 199;
    private static final String SAMPLE_DIRECTION = "UP";

    private static final int[] SAMPLE_QUEUE = {
        82, 170, 43, 140, 24, 16, 190, 75, 55, 100,
        10, 35, 125, 65, 180, 5, 90, 150, 30, 110
    };

    // result
    public static class Result {

        ArrayList<Integer> sequence = new ArrayList<>();
        ArrayList<Integer> movements = new ArrayList<>();

        int totalMovement = 0;
        double averageSeek = 0;
    }


    // scan algorithm
    public static Result schedule(
            int[] requests, int head, int maxCylinder, String direction) {

        // sort requests
        Arrays.sort(requests);

        Result result = new Result();

        int currentHead = head;

        result.sequence.add(head);


        // scan UP
        if (direction.equals("UP")) {

            for (int request : requests) {

                if (request >= head) {

                    int movement = Math.abs(currentHead - request);

                    result.movements.add(movement);
                    result.totalMovement += movement;
                    currentHead = request;
                    result.sequence.add(request);
                }
            }

            // move to maximum cylinder
            if (currentHead != maxCylinder) {

                int movement = maxCylinder - currentHead;

                result.movements.add(movement);
                result.totalMovement += movement;
                currentHead = maxCylinder;
                result.sequence.add(maxCylinder);
            }

            // reverse
            for (int i = requests.length - 1; i >= 0; i--) {

                if (requests[i] < head) {

                    int movement = Math.abs(currentHead - requests[i]);

                    result.movements.add(movement);
                    result.totalMovement += movement;
                    currentHead = requests[i];
                    result.sequence.add(requests[i]);
                }
            }
        }


        // scan DOWN
        else {

            for (int i = requests.length - 1; i >= 0; i--) {

                if (requests[i] <= head) {

                    int movement = Math.abs(currentHead - requests[i]);

                    result.movements.add(movement);
                    result.totalMovement += movement;
                    currentHead = requests[i];
                    result.sequence.add(requests[i]);
                }
            }

            // move to 0
            if (currentHead != 0) {

                int movement = currentHead;

                result.movements.add(movement);
                result.totalMovement += movement;

                currentHead = 0;
                result.sequence.add(0);
            }

            // reverse
            for (int request : requests) {

                if (request > head) {

                    int movement = Math.abs(currentHead - request);

                    result.movements.add(movement);
                    result.totalMovement += movement;

                    currentHead = request;
                    result.sequence.add(request);
                }
            }
        }

        // calculate seek distance
        result.averageSeek = (double) result.totalMovement / requests.length;

        return result;
    }


    // main
    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.println("= SCAN DISK SCHEDULING =");
        System.out.println("1 - Enter my own values");
        System.out.println("2 - Load sample data");

        int choice = getValidRange(input, "Select: ", 1, 2);

        int n;
        int maxCylinder;
        int head;
        int[] requests;
        String direction;


        // manual
        if (choice == 1) {

            n = getValidRange(input, "Number of requests: ", 20, 100);
            maxCylinder = getValidRange( input, "Highest cylinder number: ", 1, 199);
            head = getValidRange(input, "Starting head position: ", 0, maxCylinder);
            requests = new int[n];

            System.out.println("\nEnter the requests:");

            for (int i = 0; i < n; i++) {

                requests[i] = getValidRange(
                    input, "Request " + (i + 1) + ": ",
                    0, maxCylinder
                );
            }

            direction = getDirection(input);
        }

        // sample input
        else {
            n = SAMPLE_QUEUE.length;
            maxCylinder = SAMPLE_MAX_CYLINDER;
            head = SAMPLE_HEAD;
            direction = SAMPLE_DIRECTION;
            requests = SAMPLE_QUEUE.clone();

            System.out.println("\n--- Sample data loaded ---");
            System.out.println("Number of requests: " + n);
            System.out.println("Maximum cylinder: " + maxCylinder);
            System.out.println("Initial head: " + head);
            System.out.println("Direction: " + direction);
            System.out.println("Request queue: " + Arrays.toString(requests));
        }

        // run scan
        Result result = schedule(requests, head, maxCylinder, direction);

        // results
        printReport(result);
        displayGraph(result.sequence);
        input.close();
    }


    // display
    static void printReport(Result result) {

        System.out.println("\n= SCAN RESULT =");
        System.out.println("\nSeek Sequence:");
        System.out.println(result.sequence);
        System.out.println("\nHead Movement:");

        for (int i = 0; i < result.movements.size(); i++) {

            System.out.println(
                result.sequence.get(i) + " -> " +
                result.sequence.get(i + 1) + " = " +
                result.movements.get(i)
            );
        }

        System.out.println("\nTotal Head Movement: " + result.totalMovement);

        System.out.printf(
            "Average Seek Distance: %.2f%n",
            result.averageSeek
        );
    }


    // graph display
    static void displayGraph(ArrayList<Integer> sequence) {
        System.out.println("\n=== HEAD MOVEMENT GRAPH ===");
        for (int i = 0; i < sequence.size(); i++) {
            System.out.print("Step " + i + " | ");

            for (int j = 0; j < sequence.get(i); j += 5) {
                System.out.print(" ");
            }

            System.out.println("* " + sequence.get(i));
        }
    }


    // INTEGER INPUT VALIDATION
    public static int getInteger(Scanner input, String message) {

        while (true) {

            System.out.print(message);

            if (input.hasNextInt()) {
                return input.nextInt();
            }

            System.out.println("Invalid input! Please enter an integer.");
            input.next();
        }
    }


    // range validation
    public static int getValidRange(
            Scanner input, String message, int min, int max) {

        while (true) {

            int number = getInteger(input, message);
            if (number >= min && number <= max) {
                return number;
            }

            System.out.println(
                "Invalid input! Enter a value between " +
                min + " and " + max + "."
            );
        }
    }


    // direction validation
    public static String getDirection(Scanner input) {

        while (true) {

            System.out.print("Initial direction (UP/DOWN): ");
            String direction = input.next().toUpperCase();
            if (direction.equals("UP") || direction.equals("DOWN")) {
                return direction;
            }

            System.out.println("Invalid direction! Enter UP or DOWN.");
        }
    }
}
