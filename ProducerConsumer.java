
package com.smarttask;

import java.util.LinkedList;
import java.util.Queue;

// Shared resource
class TaskBuffer {

    private Queue<String> tasks = new LinkedList<>();
    private final int capacity = 3;
    private boolean productionComplete = false;

    // Producer adds tasks
    public synchronized void addTask(String task)
            throws InterruptedException {

        while (tasks.size() == capacity) {
            System.out.println("Buffer is full. Producer is waiting...");
            wait();
        }

        tasks.add(task);

        System.out.println("Producer added: " + task);

        // Notify waiting consumer
        notify();
    }

    // Consumer removes tasks
    public synchronized String getTask()
            throws InterruptedException {

        while (tasks.isEmpty() && !productionComplete) {
            System.out.println("Buffer is empty. Consumer is waiting...");
            wait();
        }

        if (tasks.isEmpty() && productionComplete) {
            return null;
        }

        String task = tasks.remove();

        System.out.println("Consumer processing: " + task);

        // Notify waiting producer
        notify();

        return task;
    }

    // Inform consumer that no more tasks will be produced
    public synchronized void finishProduction() {
        productionComplete = true;
        notify();
    }
}

// Producer thread
class Producer extends Thread {

    private TaskBuffer buffer;

    public Producer(TaskBuffer buffer) {
        this.buffer = buffer;
    }

    public void run() {

        try {
            for (int i = 1; i <= 6; i++) {

                String task = "Customer Task " + i;

                buffer.addTask(task);

                Thread.sleep(300);
            }

            buffer.finishProduction();

            System.out.println("Producer finished generating tasks.");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            buffer.finishProduction();
            System.out.println("Producer interrupted.");
        }
    }
}

// Consumer thread
class Consumer extends Thread {

    private TaskBuffer buffer;

    public Consumer(TaskBuffer buffer) {
        this.buffer = buffer;
    }

    public void run() {

        try {
            while (true) {

                String task = buffer.getTask();

                if (task == null) {
                    break;
                }

                Thread.sleep(500);
            }

            System.out.println("Consumer completed all tasks.");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Consumer interrupted.");
        }
    }
}

// Main class
public class ProducerConsumer {

    public static void main(String[] args) {

        TaskBuffer buffer = new TaskBuffer();

        Producer producer = new Producer(buffer);
        Consumer consumer = new Consumer(buffer);

        System.out.println("Smart Task Processing System Started.\n");

        producer.start();
        consumer.start();

        try {
            producer.join();
            consumer.join();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Main thread interrupted.");
        }

        System.out.println("\nAll customer tasks processed successfully.");
    }
}
