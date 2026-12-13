/*
 * The Curse - a dynamic survival challenge plugin with plague-style siege events.
 * Copyright (C) 2026 Carmelo Santana
 *
 * This program is free software: you can redistribute it and/or modify it under the
 * terms of the GNU Affero General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later version.
 * See the LICENSE file at the project root for the full license text.
 */
package org.xpfarm.curse.utils;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/**
 * Writes snapshots of a file off the main thread, one at a time, in order. Snapshots
 * that arrive while a write is queued replace it, so a burst of saves costs one write.
 */
public final class CoalescingWriter {

    private final Path target;
    private final Consumer<IOException> onError;
    private final AtomicReference<String> pending = new AtomicReference<>();
    private final ExecutorService executor;

    public CoalescingWriter(Path target, String threadName, Consumer<IOException> onError) {
        this.target = target;
        this.onError = onError;
        this.executor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, threadName);
            t.setDaemon(true);
            return t;
        });
    }

    /** Queues a snapshot; only the newest pending snapshot is written. */
    public void submit(String snapshot) {
        if (pending.getAndSet(snapshot) == null) {
            executor.execute(this::drain);
        }
    }

    private void drain() {
        String snapshot = pending.getAndSet(null);
        if (snapshot == null) {
            return;
        }
        try {
            AtomicFiles.write(target, snapshot);
        } catch (IOException e) {
            onError.accept(e);
        }
    }

    /** Stops accepting work and waits (bounded) for queued writes to finish. */
    public void shutdown(long timeout, TimeUnit unit) {
        executor.shutdown();
        try {
            executor.awaitTermination(timeout, unit);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
