package ru.pizzamenu.network;

import java.util.ArrayDeque;
import java.util.Deque;

final class ServerTasks {
    private static final int MAX_QUEUED_REQUESTS = 1024;
    private static final int TASKS_PER_TICK = 100;
    private final Deque<Runnable> tasks = new ArrayDeque<>();
    private boolean active;

    synchronized void start() {
        tasks.clear();
        active = true;
    }

    synchronized boolean offerRequest(Runnable task) {
        if (!active || tasks.size() >= MAX_QUEUED_REQUESTS) return false;
        tasks.addLast(task);
        return true;
    }

    synchronized void enqueueLocal(Runnable task) {
        if (active) tasks.addLast(task);
    }

    private synchronized Runnable poll() {
        return tasks.pollFirst();
    }

    void drainTick() {
        for (int i = 0; i < TASKS_PER_TICK; i++) {
            Runnable task = poll();
            if (task == null) return;
            task.run();
        }
    }

    synchronized void stop() {
        active = false;
        tasks.clear();
    }
}
