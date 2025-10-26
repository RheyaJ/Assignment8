package concurrencydemo;
import java.util.*;
import java.util.concurrent.*;

import static concurrencydemo.Util.log;

public class Task1{
    public static void run() throws InterruptedException {
        log("=== Task1: CompletableFuture Async Demo ===");
        ExecutorService exservice = Executors.newFixedThreadPool(5);

        List<CompletableFuture<Void>> t = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            int id = i;
            CompletableFuture<Void> cf = CompletableFuture
                    .supplyAsync(() -> {
                        log("Task " + id + " started...");
                        int sec = 1 + (id % 3);
                        try {
                            Thread.sleep(sec * 1000L);
                        }
                        catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            throw new RuntimeException("Task interrupted "+id,e);
                        }
                        if (id == 2 || id == 4)
                            throw new IllegalStateException("Simulated failure " + id);
                        return "result-" + id;
                    }, exservice)
                    .thenApply(r -> {
                        log("Transforming " + r);
                        return r.toUpperCase();
                    })
                    .exceptionally(ex -> {
                        log("Handled error: " + ex.getMessage());
                        return "FALLBACK-" + id;
                    })
                    .thenAccept(finalR -> log("Final result: " + finalR));

            t.add(cf);
            log("Submitted task " + id);
        }

        for (int i = 0; i < 3; i++) {
            log("Main doing work " + i);
            Thread.sleep(300);
        }

        try{
            CompletableFuture.allOf(t.toArray(new CompletableFuture[0])).join();
        }
        catch (CompletionException e) {
          log("Caught CompletionException: "+e.getCause());
        }
        catch (Exception e) {
            log("Unexpected exception: "+e);
        }

        exservice.shutdown();
        exservice.awaitTermination(5,TimeUnit.SECONDS);
        log("All tasks completed.");

    }

    public static void main(String[] args) throws Exception {
        run();
    }
}
