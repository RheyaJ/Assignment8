package concurrencydemo;

import java.util.concurrent.*;

import static concurrencydemo.Util.log;

public class Task5{

    public static void run() throws InterruptedException {
        log("=== Task5: CyclicBarrier Game Demo ===");

        CyclicBarrier cb = new CyclicBarrier(3, () ->
                log("ALL PLAYERS READY! Game starting..."));

        ExecutorService ex = Executors.newFixedThreadPool(3);

        for (int i = 1; i <= 3; i++) {
            int id = i;
            ex.submit(() -> {
                try {
                    // Round 1
                    log("Player " + id + " loading game...");
                    Thread.sleep((long) (Math.random() * 2000 + 1000));
                    log("Player " + id + " LOADED, waiting for others...");
                    cb.await();

                    log("Player " + id + " playing Round 1...");
                    Thread.sleep(1500);
                    log("Player " + id + " finished Round 1, waiting...");
                    cb.await();

                    // Round 2
                    log("Player " + id + " playing Round 2...");
                    Thread.sleep(1000);
                    log("Player " + id + " completed!");

                } catch (InterruptedException e) {
                    log("Player " + id + ": barrier broken!"+e.getMessage());
                } catch (BrokenBarrierException e) {
                    Thread.currentThread().interrupt();
                    log("Player "+id+ "interrupted.");
                } catch (Exception e) {
                    log("Player "+id+"error: "+e.getMessage());
                }
            });
            Thread.sleep(300);
        }

        ex.shutdown();
        ex.awaitTermination(10, TimeUnit.SECONDS);
        log("Game simulation complete.");
    }

    public static void main(String[] args) throws Exception {
        run();
    }
}
