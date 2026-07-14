package Shortner.UrlShortner.util;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests validating the uniqueness and concurrency thread-safety of SnowflakeIdGenerator.
 */
class SnowflakeIdGeneratorTest {

    /**
     * Verifies that serial calls on a single thread produce distinct sequential IDs.
     */
    @Test
    void testNextIdUniquenessSingleThreaded() {
        SnowflakeIdGenerator generator = new SnowflakeIdGenerator(1, 1);
        int totalIds = 10000;
        Set<Long> ids = new HashSet<>();

        for (int i = 0; i < totalIds; i++) {
            ids.add(generator.nextId());
        }

        assertEquals(totalIds, ids.size(), "Duplicate IDs were generated in sequential execution!");
    }

    /**
     * Verifies that concurrent calls across a thread pool produce distinct sequential IDs,
     * validating the thread-safety of the synchronized generation logic.
     */
    @Test
    void testNextIdUniquenessMultiThreaded() throws InterruptedException {
        SnowflakeIdGenerator generator = new SnowflakeIdGenerator(1, 1);
        int threadCount = 20;
        int idsPerThread = 500;
        int totalIds = threadCount * idsPerThread;

        // ConcurrentHashMap.newKeySet() creates a thread-safe concurrent Set.
        Set<Long> ids = ConcurrentHashMap.newKeySet();
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                for (int j = 0; j < idsPerThread; j++) {
                    ids.add(generator.nextId());
                }
            });
        }

        executor.shutdown();
        boolean finished = executor.awaitTermination(5, TimeUnit.SECONDS);

        assertTrue(finished, "Threads did not complete execution within timeframe");
        assertEquals(totalIds, ids.size(), "Duplicate IDs were generated in concurrent execution!");
    }
}
