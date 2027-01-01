// FRAGMENT
// Stops an executor at once and ignores later tasks.
// Suggested name: shutdownQuietly.
public static void b6(ExecutorService executor) {
    if (executor instanceof ThreadPoolExecutor) {
        ((ThreadPoolExecutor) executor).setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardPolicy());
    }
    executor.shutdownNow();
}
