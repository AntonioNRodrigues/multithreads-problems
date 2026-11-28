import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

class VolatileExampleTest {

    @Test
    void flagWrittenByAnotherThreadBecomesVisible() throws InterruptedException {
        VolatileExample example = new VolatileExample();
        CountDownLatch writerFinished = new CountDownLatch(1);

        Thread writer = new Thread(() -> {
            example.setFlag(true);
            writerFinished.countDown();
        });
        writer.start();

        assertTrue(writerFinished.await(5, TimeUnit.SECONDS));
        assertTrue(awaitFlag(example, Duration.ofSeconds(5)));
        writer.join(5_000);
    }

    private static boolean awaitFlag(VolatileExample example, Duration timeout) throws InterruptedException {
        long deadlineNanos = System.nanoTime() + timeout.toNanos();
        while (!example.getFlag() && System.nanoTime() < deadlineNanos) {
            Thread.sleep(10);
        }
        return example.getFlag();
    }
}
