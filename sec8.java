import java.util.concurrent.Semaphore;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.Random;

public class SemaphoreExample {
    
    // مثال 1: Semaphore كعداد لعدد الموارد المتاحة
    private static class LimitedResourcePool {
        private final Semaphore semaphore;
        private final int totalResources;
        
        public LimitedResourcePool(int maxConcurrentAccess) {
            this.semaphore = new Semaphore(maxConcurrentAccess);
            this.totalResources = maxConcurrentAccess;
        }
        
        public void useResource(String threadName) {
            try {
                System.out.println(threadName + " يحاول الحصول على مورد...");
                semaphore.acquire(); // تقليل العداد
                
                System.out.println(threadName + " حصل على مورد. "
                                 + "الموارد المتبقية: " + semaphore.availablePermits() 
                                 + "/" + totalResources);
                
                // استخدام المورد
                Thread.sleep(new Random().nextInt(1000) + 500);
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                semaphore.release(); // زيادة العداد
                System.out.println(threadName + " أطلق المورد.");
            }
        }
        
        // محاولة الحصول على المورد مع timeout
        public boolean tryUseResource(String threadName, long timeout) {
            try {
                System.out.println(threadName + " يحاول الحصول على مورد مع timeout...");
                if (semaphore.tryAcquire(timeout, TimeUnit.MILLISECONDS)) {
                    System.out.println(threadName + " حصل على مورد.");
                    Thread.sleep(800);
                    semaphore.release();
                    return true;
                } else {
                    System.out.println(threadName + " فشل في الحصول على مورد (timeout).");
                    return false;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
    }
    
    // مثال 2: Semaphore مع الحصول على أكثر من تصريح واحد
    private static class MultiPermitResource {
        private final Semaphore semaphore = new Semaphore(10);
        private final Random random = new Random();
        
        public void useMultipleResources(String threadName, int requiredPermits) {
            try {
                System.out.println(threadName + " يحتاج إلى " + requiredPermits + " تصريح(ات)");
                
                if (semaphore.tryAcquire(requiredPermits, 2, TimeUnit.SECONDS)) {
                    System.out.println(threadName + " حصل على " + requiredPermits 
                                     + " تصريح(ات). التصاريح المتبقية: " 
                                     + semaphore.availablePermits());
                    
                    // استخدام الموارد
                    Thread.sleep(1000);
                    
                    // إطلاق جميع التصاريح
                    semaphore.release(requiredPermits);
                    System.out.println(threadName + " أطلق " + requiredPermits + " تصريح(ات).");
                } else {
                    System.out.println(threadName + " فشل في الحصول على الموارد.");
                }
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
    
    // مثال 3: Binary Semaphore (مثل Mutex)
    private static class SharedCounterWithSemaphore {
        private int counter = 0;
        private final Semaphore mutex = new Semaphore(1); // Binary semaphore
        
        public void increment() {
            try {
                mutex.acquire();
                counter++;
                System.out.println(Thread.currentThread().getName() 
                                 + " زاد العداد إلى: " + counter);
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                mutex.release();
            }
        }
        
        public int getCounter() {
            try {
                mutex.acquire();
                return counter;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return -1;
            } finally {
                mutex.release();
            }
        }
    }
    
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== أمثلة على استخدام Semaphore ===");
        
        // مثال 1: موارد محدودة
        System.out.println("\n1. مثال موارد محدودة (3 موارد فقط):");
        LimitedResourcePool pool = new LimitedResourcePool(3);
        ExecutorService executor1 = Executors.newFixedThreadPool(10);
        
        for (int i = 1; i <= 10; i++) {
            final int threadId = i;
            executor1.execute(() -> pool.useResource("Thread-" + threadId));
        }
        
        executor1.shutdown();
        executor1.awaitTermination(5, TimeUnit.SECONDS);
        
        // مثال 2: استخدام متعدد التصاريح
        System.out.println("\n2. مثال استخدام متعدد التصاريح:");
        MultiPermitResource multiResource = new MultiPermitResource();
        ExecutorService executor2 = Executors.newFixedThreadPool(5);
        
        for (int i = 1; i <= 5; i++) {
            final int threadId = i;
            executor2.execute(() -> {
                multiResource.useMultipleResources("Worker-" + threadId, 
                    new Random().nextInt(4) + 1);
            });
        }
        
        executor2.shutdown();
        executor2.awaitTermination(3, TimeUnit.SECONDS);
        
        // مثال 3: عداد مشترك
        System.out.println("\n3. مثال عداد مشترك باستخدام Binary Semaphore:");
        SharedCounterWithSemaphore sharedCounter = new SharedCounterWithSemaphore();
        ExecutorService executor3 = Executors.newFixedThreadPool(5);
        
        for (int i = 0; i < 10; i++) {
            executor3.execute(sharedCounter::increment);
        }
        
        executor3.shutdown();
        executor3.awaitTermination(2, TimeUnit.SECONDS);
        
        System.out.println("القيمة النهائية للعداد: " + sharedCounter.getCounter());
    }
}