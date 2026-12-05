package ru.pizzamenu.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class ServerTasksTest {
    @Test
    public void limitsRemoteBacklogWithoutDroppingLocalInventoryWork() {
        ServerTasks tasks = new ServerTasks();
        tasks.start();
        List<Integer> processed = new ArrayList<>();
        for (int i = 0; i < 1024; i++) {
            final int sequence = i;
            assertTrue(tasks.offerRequest(() -> processed.add(sequence)));
        }
        assertFalse(tasks.offerRequest(() -> processed.add(-1)));
        tasks.enqueueLocal(() -> processed.add(1024));

        tasks.drainTick();
        assertEquals(100,processed.size());

        for (int tick = 0; tick < 10; tick++) tasks.drainTick();
        assertEquals(1025,processed.size());
        for (int i = 0; i < 1025; i++) assertEquals(i,processed.get(i).intValue());
    }

    @Test
    public void restartDiscardsWorkFromPreviousServer() {
        ServerTasks tasks = new ServerTasks();
        tasks.start();
        List<String> processed = new ArrayList<>();
        tasks.enqueueLocal(() -> processed.add("old"));
        tasks.stop();
        assertFalse(tasks.offerRequest(() -> processed.add("stopped")));
        tasks.start();
        tasks.enqueueLocal(() -> processed.add("new"));
        tasks.drainTick();
        assertEquals(Arrays.asList("new"),processed);
    }
}
