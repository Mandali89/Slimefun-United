package com.xzavier0722.mc.plugin.slimefun4.storage.task;

import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DelayedTask {
    private static final Logger log = LoggerFactory.getLogger(DelayedTask.class);
    private final Runnable task;
    private long runAfter = 0;
    private boolean executed = false;

    public DelayedTask(long delay, TimeUnit unit, Runnable task) {
        this.task = task;
        setRunAfter(delay, unit);
    }

    public synchronized void setRunAfter(long delay, TimeUnit unit) {
        runAfter = System.currentTimeMillis() + unit.toMillis(delay);
    }

    public synchronized boolean rescheduleIfPending(long delay, TimeUnit unit) {
        if (executed) {
            return false;
        }
        setRunAfter(delay, unit);
        return true;
    }

    public boolean tryRun() {
        return tryRun(false);
    }

    synchronized boolean tryRun(boolean force) {
        if (executed) {
            return true;
        }
        if (!force && System.currentTimeMillis() < runAfter) {
            return false;
        }

        try {
            task.run();
            executed = true;
            return true;
        } catch (Exception e) {
            log.warn("An error occurred while running delayed task", e);
            return false;
        }
    }

    public synchronized boolean isExecuted() {
        return executed;
    }

    public void runUnsafely() {
        tryRun(true);
    }
}
