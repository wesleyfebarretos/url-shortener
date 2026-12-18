package io.github.wesleyfebarretos.urlshortener.idgenerator.testutils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ConcurrentCalls {
    private ConcurrentCalls () {}

    public static <T> List<T> run(int workers, int callsPerWorker, Callable<T> call) throws Exception {
        if (workers < 1 || callsPerWorker < 1) {
            throw new IllegalArgumentException("workers and callsPerWorker must be positive");
        }

        var barrier = new CyclicBarrier(workers);

        var tasks = new ArrayList<Callable<List<T>>>();

        for (int i = 0; i < workers; i++) {
            tasks.add(() -> {
                barrier.await(10, TimeUnit.SECONDS);

                var results = new ArrayList<T>(callsPerWorker);

                for (int j = 0; j < callsPerWorker; j++) {
                    if (Thread.currentThread().isInterrupted()) {
                        throw new InterruptedException("worker cancelled");
                    }
                    results.add(call.call());
                }

                return results;
            });
        }


        try(var executor = Executors.newFixedThreadPool(workers)) {
            var futures = executor.invokeAll(tasks, 30, TimeUnit.SECONDS);

            List<T> results = new ArrayList<>(Math.multiplyExact(workers, callsPerWorker));

            for (var future : futures) {
                if(future.isCancelled()) {
                    throw new TimeoutException("Execution exceeded timeout of " + 30);
                }

                results.addAll(future.get());
            }

            return results;
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception ex) throw ex;
            if (cause instanceof Error err) throw err;
            throw e;
        }
    }
}
