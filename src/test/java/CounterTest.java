import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CounterTest {

    @Test
    void incrementsAreSafeWhenTwoThreadsUpdateTheSameCounter() throws InterruptedException {
        Counter counter = new Counter();

        Thread first = new Thread(() -> increment(counter, 1_000));
        Thread second = new Thread(() -> increment(counter, 1_000));

        first.start();
        second.start();

        first.join(5_000);
        second.join(5_000);

        assertEquals(Thread.State.TERMINATED, first.getState());
        assertEquals(Thread.State.TERMINATED, second.getState());
        assertEquals(2_000, counter.getCount());
    }

    private static void increment(Counter counter, int times) {
        for (int i = 0; i < times; i++) {
            counter.increment();
        }
    }
}
