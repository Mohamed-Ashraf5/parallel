package lab6;

import java.util.LinkedList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class LockQueueDemo {

    private final ReentrantLock mutex = new ReentrantLock();
    private final Condition canAdd = mutex.newCondition();
    private final Condition canRemove = mutex.newCondition();

    private static final int LIMIT = 10;
    private static final LinkedList<String> buffer = new LinkedList<>();

    public void start() throws InterruptedException {

        System.out.println("=== Producer Consumer Using ReentrantLock ===");
        buffer.clear();

        Thread pA = new Thread(() -> {
            ProducerUnit p = new ProducerUnit();
            for (int i = 0; i < 5; i++) {
                p.add("A-" + i);
                sleep(500);
            }
        }, "Producer-A");

        Thread pB = new Thread(() -> {
            ProducerUnit p = new ProducerUnit();
            for (int i = 0; i < 5; i++) {
                p.add("B-" + i);
                sleep(700);
            }
        }, "Producer-B");

        Thread cA = new Thread(() -> {
            ConsumerUnit c = new ConsumerUnit();
            for (int i = 0; i < 5; i++) {
                c.remove();
                sleep(1000);
            }
        }, "Consumer-A");

        Thread cB = new Thread(() -> {
            ConsumerUnit c = new ConsumerUnit();
            for (int i = 0; i < 5; i++) {
                c.remove();
                sleep(1200);
            }
        }, "Consumer-B");

        pA.start();
        pB.start();
        cA.start();
        cB.start();

        pA.join();
        pB.join();
        cA.join();
        cB.join();

        System.out.println("\n=== Execution Finished ===");
    }

    private void sleep(long ms) {
        try {
            TimeUnit.MILLISECONDS.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    class ProducerUnit {

        void add(String item) {
            mutex.lock();
            try {
                while (buffer.size() >= LIMIT) {
                    System.out.println(Thread.currentThread().getName() + " waiting to add");
                    canAdd.await();
                }
                buffer.add(item);
                System.out.println(Thread.currentThread().getName()
                        + " added " + item + " | size=" + buffer.size());
                canRemove.signalAll();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                mutex.unlock();
            }
        }
    }

    class ConsumerUnit {

        void remove() {
            mutex.lock();
            try {
                while (buffer.isEmpty()) {
                    System.out.println(Thread.currentThread().getName() + " waiting to remove");
                    canRemove.await();
                }
                String item = buffer.removeFirst();
                System.out.println(Thread.currentThread().getName()
                        + " removed " + item + " | size=" + buffer.size());
                canAdd.signalAll();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                mutex.unlock();
            }
        }
    }
}
