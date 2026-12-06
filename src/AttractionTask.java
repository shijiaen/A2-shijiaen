import java.util.concurrent.atomic.AtomicInteger;

/**
 * Runs a number of attraction cycles on a worker thread.
 *
 * <p>Each task adds the visitors it serves to a shared {@link AtomicInteger}.
 * Atomic operations keep the park-wide total correct even when several
 * attractions update it at the same time.</p>
 *
 * @author Student
 */
public class AttractionTask implements Runnable {

    /** The attraction whose cycles are run by this task. */
    private final Attraction attraction;

    /** The number of cycles the task should run. */
    private final int cycles;

    /** The park-wide total of visitors served, shared by all tasks. */
    private final AtomicInteger parkWideTotal;

    /** A short pause between cycles so that the concurrent activity is visible. */
    private final long pauseMillis;

    /**
     * Creates a task that pauses briefly between cycles.
     *
     * @param attraction   the attraction to run
     * @param cycles       the number of cycles to run
     * @param parkWideTotal the shared park-wide total
     */
    public AttractionTask(Attraction attraction, int cycles, AtomicInteger parkWideTotal) {
        this(attraction, cycles, parkWideTotal, 100);
    }

    /**
     * Creates a task with an explicit pause between cycles.
     *
     * @param attraction    the attraction to run
     * @param cycles        the number of cycles to run
     * @param parkWideTotal the shared park-wide total
     * @param pauseMillis   the pause between cycles in milliseconds
     */
    public AttractionTask(Attraction attraction, int cycles, AtomicInteger parkWideTotal,
                          long pauseMillis) {
        if (attraction == null) {
            throw new IllegalArgumentException("A task needs an attraction.");
        }
        if (cycles < 0) {
            throw new IllegalArgumentException("A task cannot run a negative number of cycles.");
        }
        if (parkWideTotal == null) {
            throw new IllegalArgumentException("A task needs a shared park-wide total.");
        }
        this.attraction = attraction;
        this.cycles = cycles;
        this.parkWideTotal = parkWideTotal;
        this.pauseMillis = Math.max(0, pauseMillis);
    }

    /**
     * Runs the requested cycles and updates the shared total after each one.
     */
    @Override
    public void run() {
        for (int i = 0; i < cycles; i++) {
            int served = attraction.runCycle();
            int newTotal = parkWideTotal.addAndGet(served);
            System.out.println("CONCURRENT | " + attraction.describe() + " added " + served
                    + " visitor(s); park-wide total is now " + newTotal + ".");

            try {
                Thread.sleep(pauseMillis);
            } catch (InterruptedException ex) {
                // Restore the interrupt flag and stop this task cleanly.
                Thread.currentThread().interrupt();
                System.out.println("CONCURRENT | " + attraction.describe()
                        + " was interrupted and stopped early.");
                return;
            }
        }
    }
}
