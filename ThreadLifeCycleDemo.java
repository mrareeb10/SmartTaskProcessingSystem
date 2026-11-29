
package com.smarttask;

class CalculationThread extends Thread {

    private volatile boolean running = true;

    public void run() {
        int taskNumber = 1;

        while (running) {
            int quantity = taskNumber * 2;
            int price = 500;
            int totalCost = quantity * price;

            System.out.println(
                "Calculation Thread: Task " + taskNumber +
                " | Total Cost = Rs. " + totalCost
            );

            taskNumber++;

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                if (!running) {
                    break;
                }
            }
        }

        System.out.println("Calculation Thread stopped.");
    }

    public void stopTask() {
        running = false;
        interrupt();
    }
}

class LoggingThread extends Thread {

    private volatile boolean running = true;

    public void run() {
        int logNumber = 1;

        while (running) {
            System.out.println(
                "Logging Thread: Recording activity " + logNumber
            );

            logNumber++;

            try {
                Thread.sleep(700);
            } catch (InterruptedException e) {
                if (!running) {
                    break;
                }
            }
        }

        System.out.println("Logging Thread stopped.");
    }

    public void stopTask() {
        running = false;
        interrupt();
    }
}

public class ThreadLifeCycleDemo {

    public static void main(String[] args) {

        CalculationThread calculation = new CalculationThread();
        LoggingThread logger = new LoggingThread();

        System.out.println("Smart Task Processing System Started.");

        // start() creates and starts both threads
        calculation.start();
        logger.start();

        try {
            // Main thread sleeps for 2 seconds
            Thread.sleep(2000);

            System.out.println("\nStopping both threads...");

            // Request safe termination
            calculation.stopTask();
            logger.stopTask();

            // Main thread waits for both threads to finish
            calculation.join();
            logger.join();

        } catch (InterruptedException e) {
            System.out.println("Main thread interrupted.");
            calculation.stopTask();
            logger.stopTask();
            Thread.currentThread().interrupt();
        }

        System.out.println("\nAll tasks completed successfully.");
    }
}
