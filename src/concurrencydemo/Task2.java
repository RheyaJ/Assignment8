package concurrencydemo;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;

import static concurrencydemo.Util.log;

public class Task2 {

    static class BoundedBuffer<T> {
        private final Deque<T> buf = new ArrayDeque<>();
        private final int c;
        private final ReentrantLock lock = new ReentrantLock();
        private final Condition notEmpty = lock.newCondition();
        private final Condition notFull = lock.newCondition();

        BoundedBuffer(int capacity) {
            this.c = capacity;
        }

        void produce(T item) throws InterruptedException {
            lock.lock();
            try {
                while (buf.size() == c) {
                    log("Buffer full, waiting...");
                    notFull.await();
                }
                buf.addLast(item);
                log("Produced " + item + " (size=" + buf.size() + ")");
                notEmpty.signal();
            } finally {
                lock.unlock();
            }
        }

        T consume() throws InterruptedException {
            lock.lock();
            try {
                while (buf.isEmpty()) {
                    log("Buffer empty, waiting...");
                    notEmpty.await(2, TimeUnit.SECONDS);
                }
                T item = buf.removeFirst();
                log("Consumed " + item + " (size=" + buf.size() + ")");
                notFull.signal();
                return item;
            } finally {
                lock.unlock();
            }
        }
    }

    public static void run() throws InterruptedException {
        log("=== Task2: Producer-Consumer Demo ===");
        BoundedBuffer<Integer> buf = new BoundedBuffer<>(3);

        Runnable producer = () -> {
            try {
                for (int i = 1; i <= 6; i++) {
                    buf.produce(i);
                    Thread.sleep(300);
                }
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log("Producer interrupted safely");
            } catch (Exception e) {
                log("Producer exception: "+e.getMessage());
            }
        };

        Runnable consumer = () -> {
            try {
                for (int i = 1; i <= 6; i++) {
                    buf.consume();
                    Thread.sleep(500);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log("Consumer interrupted");
            } catch (Exception e) {
                log("Consumer exception: "+e.getMessage());
            }
        };

        ExecutorService ex = Executors.newFixedThreadPool(2);
        ex.execute(producer);
        ex.execute(consumer);
        ex.shutdown();
        ex.awaitTermination(5, TimeUnit.SECONDS);
        log("Producer-Consumer complete.");
    }

    public static void main(String[] args) throws Exception {
        run();
    }
}
