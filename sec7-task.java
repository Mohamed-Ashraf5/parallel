import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ReadWriteLockExample {
    
    // قاعدة بيانات مشتركة
    private static class SharedDatabase {
        private final List<String> data = new ArrayList<>();
        private final ReadWriteLock lock = new ReentrantReadWriteLock();
        private final Lock readLock = lock.readLock();
        private final Lock writeLock = lock.writeLock();
        
        // إضافة بيانات (تتطلب write lock)
        public void addData(String item) {
            writeLock.lock();
            try {
                System.out.println(Thread.currentThread().getName() + 
                                 " يكتب: " + item);
                data.add(item);
                Thread.sleep(100); // محاكاة وقت الكتابة
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                writeLock.unlock();
            }
        }
        
        // قراءة البيانات (تتطلب read lock)
        public void readData() {
            readLock.lock();
            try {
                System.out.println(Thread.currentThread().getName() + 
                                 " يقرأ: " + data.size() + " عنصر");
                // قراءة متعددة يمكن أن تحدث في نفس الوقت
                Thread.sleep(50); // محاكاة وقت القراءة
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                readLock.unlock();
            }
        }
        
        // قراءة مع إمكانية الترقية للكتابة
        public void updateData(String oldItem, String newItem) {
            // الحصول على read lock أولاً
            readLock.lock();
            try {
                if (data.contains(oldItem)) {
                    // تحرير read lock والحصول على write lock
                    readLock.unlock();
                    writeLock.lock();
                    try {
                        int index = data.indexOf(oldItem);
                        if (index != -1) {
                            data.set(index, newItem);
                            System.out.println(Thread.currentThread().getName() + 
                                             " عدل: " + oldItem + " إلى " + newItem);
                        }
                    } finally {
                        // تحرير write lock والحصول على read lock مجدداً
                        writeLock.unlock();
                        readLock.lock();
                    }
                }
            } finally {
                readLock.unlock();
            }
        }
        
        // الحصول على حجم البيانات
        public int getSize() {
            readLock.lock();
            try {
                return data.size();
            } finally {
                readLock.unlock();
            }
        }
    }
    
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== مثال ReadWriteLock ===");
        
        SharedDatabase database = new SharedDatabase();
        ExecutorService executor = Executors.newFixedThreadPool(8);
        
        // إنشاء مهام قراءة وكتابة
        for (int i = 0; i < 5; i++) {
            final int writerId = i;
            executor.execute(() -> {
                for (int j = 0; j < 3; j++) {
                    database.addData("Data-W" + writerId + "-" + j);
                }
            });
        }
        
        for (int i = 0; i < 10; i++) {
            final int readerId = i;
            executor.execute(() -> {
                for (int j = 0; j < 5; j++) {
                    database.readData();
                    try {
                        Thread.sleep(new Random().nextInt(100));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            });
        }
        
        // مهام تحديث
        for (int i = 0; i < 3; i++) {
            final int updaterId = i;
            executor.execute(() -> {
                database.updateData("Data-W0-0", "Updated-Data-" + updaterId);
            });
        }
        
        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);
        
        System.out.println("الحجم النهائي: " + database.getSize());
    }
}