package concurrencydemo;
import java.util.concurrent.*;
import static concurrencydemo.Util.log;

public class Task3 {

    public static void run() throws InterruptedException {
        log("=== Task3: Parking Lot (Semaphore) ===");

        Semaphore ps = new Semaphore(3);
        ExecutorService pool = Executors.newFixedThreadPool(6);

        for (int i = 1; i <= 6; i++) {
            int carId = i;
            pool.submit(() -> {
                log("Car " + carId + " arriving...");
                try {
                    ps.acquire();
                    log("Car " + carId + " PARKED (spaces left: " + ps.availablePermits() + ")");
                    Thread.sleep(2000);
                    log("Car " + carId + " leaving...");
                    ps.release();
                    log("Car " + carId + " LEFT (spaces now: " + ps.availablePermits() + ")");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log("Car "+carId+" interrupted while parking.");
                } catch (Exception e) {
                    log("Unexpected error for car "+carId+ ": "+e.getMessage());
                }
            });
            Thread.sleep(300);
        }

        pool.shutdown();
        pool.awaitTermination(10, TimeUnit.SECONDS);
        log("Parking lot demo complete.");
    }

    public static void main(String[] args) throws Exception {
        run();
    }
}
