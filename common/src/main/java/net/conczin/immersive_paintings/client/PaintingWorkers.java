package net.conczin.immersive_paintings.client;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public enum PaintingWorkers {
    TEXTURES(2, "ImmersivePaintings-Texture-"),
    GUI(1, "ImmersivePaintings-GUI-");

    private final ExecutorService executor;

    PaintingWorkers(int threads, String prefix) {
        executor = Executors.newFixedThreadPool(threads,
                Thread.ofPlatform().daemon(true).name(prefix, 1).factory());
    }

    public synchronized void submit(Runnable task) {
        if (!executor.isShutdown()) {
            executor.submit(task);
        }
    }

    private synchronized void stop() {
        executor.shutdownNow();
    }

    public static void shutdown() {
        for (PaintingWorkers workers : values()) {
            workers.stop();
        }
    }
}
