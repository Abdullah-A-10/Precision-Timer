public class Stopwatch {
    private boolean running;
    private long startTime;
    private long endTime;
    private long elapsedTime;

    public Stopwatch() {
        reset();
    }
    //Start or resume the stopwatch
    public void start() {
        if (!running) {
            startTime = System.nanoTime();
            running = true;
        }
    }
    // Pause the stopwatch
    public void pause() {
        if (running) {
            endTime = System.nanoTime();
            elapsedTime += (endTime - startTime);
            running = false;
        }
    }
    //Reset the stopwatch to initial state
    public void reset() {
        startTime = 0;
        endTime = 0;
        elapsedTime = 0;
        running = false;
    }
    // Get elapsed time safely 
    public long getElapsedTimeMillis() {
        if (running) {
            endTime = System.nanoTime();
            long totalTime= elapsedTime + (endTime - startTime);
            // Convert nanoseconds to milliseconds
            return totalTime / 1_000_000;
        }
        return elapsedTime / 1_000_000;
    }
    //Check if stopwatch is running
    public boolean isRunning() {
        return running;
    }
}