package concurrencydemo;

import java.util.concurrent.*;
import static concurrencydemo.Util.log;

public class Task4{

    public static void run() throws InterruptedException {
        log("=== Task4: Race using CountDownLatch ===");

        CountDownLatch latch = new CountDownLatch(4);
        ExecutorService ex = Executors.newFixedThreadPool(5);

        Runnable org = () -> {
            log("Race started! Waiting for all runners...");
            try {
                latch.await();
                log("ALL RUNNERS FINISHED! Race complete!");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        ex.submit(org);

        for (int i = 1; i <= 4; i++) {
            int id = i;
            ex.submit(() -> {
                try {
                    log("Runner " + id + " running...");
                    Thread.sleep((long) (Math.random() * 3000 + 1000));
                    log("Runner " + id + " FINISHED! (Remaining: " + (latch.getCount() - 1) + ")");
                    latch.countDown();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log("Runner "+id+" finished! Remaining: "+(latch.getCount()-1));
                } catch (Exception e) {
                    log("Runner "+id+" failed: "+e.getMessage());
                }
            });
            Thread.sleep(200);
        }

        ex.shutdown();
        ex.awaitTermination(10, TimeUnit.SECONDS);
        log("Race coordination complete.");
    }

    public static void main(String[] args) throws Exception {
        run();
    }
}
