package com.example.osalternativeassessment;

class Process {
    String id;
    int arrivalTime;
    int burstTime;

    int remainingTime;
    int completionTime;
    int turnaroundTime;
    int waitingTime;
    int responseTime;

    Process(String id, int arrivalTime, int burstTime) {
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.remainingTime = burstTime;
    }
}
