import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ParallelExceptionHandling {

    public static void main(String[] args) {
        System.out.println("بدء الحوسبة المتوازية مع معالجة الاستثناءات");
        
        // إنشاء Thread Pool
        ExecutorService executor = Executors.newFixedThreadPool(3);
        
        // إنشاء وتشغيل مهام متعددة
        for (int i = 1; i <= 5; i++) {
            final int taskId = i;
            executor.execute(() -> {
                try {
                    // محاكاة عمل المهمة
                    processTask(taskId);
                } catch (Exception e) {
                    // معالجة الاستثناء داخل الـ Thread
                    System.err.println("استثناء في المهمة " + taskId + ": " + e.getMessage());
                    
                    // يمكنك إضافة منطق لمعالجة الاستثناء هنا
                    handleException(taskId, e);
                }
            });
        }
        
        // إيقاف Executor
        executor.shutdown();
        
        try {
            // انتظار انتهاء جميع المهام
            executor.awaitTermination(1, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            System.err.println("تم مقاطعة الانتظار: " + e.getMessage());
        }
        
        System.out.println("انتهت جميع المهام");
    }
    
    private static void processTask(int taskId) {
        System.out.println("بدء المهمة " + taskId + " بواسطة " + 
                          Thread.currentThread().getName());
        
        // محاكاة عمل يستغرق وقت
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // محاكاة حدوث استثناء في بعض المهام
        if (taskId == 3) {
            throw new RuntimeException("خطأ محاكاة في المهمة " + taskId);
        }
        
        System.out.println("اكتملت المهمة " + taskId + " بنجاح");
    }
    
    private static void handleException(int taskId, Exception e) {
        // منطق معالجة الاستثناء
        System.out.println("جارٍ معالجة الاستثناء للمهمة " + taskId);
        // يمكنك هنا: تسجيل الخطأ، إعادة المحاولة، إلخ
    }
}