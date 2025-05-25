package com.labpro.service.threading;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ThreadManager {

    private static ThreadManager instance = new ThreadManager();
    private ExecutorService executorService;
    private ScheduledExecutorService scheduledService;

    private ThreadManager() {
        // TODO: Implementasi konstruktor default
    }

    public static ThreadManager getInstance() {
        // TODO: Implementasi metode ini
        return null;
    }

    public submitTask(Runnable task) {
        // TODO: Implementasi metode ini
        return null;
    }

    public scheduleTask(Runnable task, long delay, TimeUnit unit) {
        // TODO: Implementasi metode ini
        return null;
    }

    public shutdown() {
        // TODO: Implementasi metode ini
        return null;
    }
}
