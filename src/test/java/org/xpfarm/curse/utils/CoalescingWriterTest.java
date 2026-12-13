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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

class CoalescingWriterTest {

    @Test
    void atomicWriteReplacesTheFileAndLeavesNoTempFiles(@TempDir Path dir) throws IOException {
        Path target = dir.resolve("leaderboard.yml");
        Files.writeString(target, "old");
        AtomicFiles.write(target, "new");
        assertEquals("new", Files.readString(target));
        try (Stream<Path> files = Files.list(dir)) {
            assertEquals(1, files.count());
        }
    }

    @Test
    void lastSnapshotWinsAfterShutdown(@TempDir Path dir) throws IOException {
        Path target = dir.resolve("leaderboard.yml");
        CoalescingWriter writer = new CoalescingWriter(target, "test-writer", e -> fail(e));
        for (int i = 0; i < 50; i++) {
            writer.submit("v" + i);
        }
        writer.shutdown(5, TimeUnit.SECONDS);
        assertEquals("v49", Files.readString(target));
    }
}
