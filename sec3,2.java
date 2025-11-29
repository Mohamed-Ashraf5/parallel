
class MyThreadGroup extends ThreadGroup {
    public MyThreadGroup(String name) {
        super(name);
    }
}

// first type  Extend Thread
class MyThread extends Thread {
    public MyThread(ThreadGroup group, String name) {
        super(group, name); // assign group + name
    }

    @Override
    public void run() {
        System.out.println(getName() + " | Priority: " + getPriority() +
                " | Group: " + getThreadGroup().getName() +
                " | State: " + getState());
    }
}

// Implement Runnable
class MyRunnable implements Runnable {
    @Override
    public void run() {
        Thread t = Thread.currentThread();
        System.out.println(t.getName() + " | Priority: " + t.getPriority() +
                " | Group: " + t.getThreadGroup().getName() +
                " | State: " + t.getState());
    }
}

public class Main {
    public static void main(String[] args) throws InterruptedException {

        //  CREATE THREAD GROUP 
        ThreadGroup group = new ThreadGroup("MyGroup");

        // THREAD USING EXTENDS THREAD 
        MyThread t1 = new MyThread(group, "Extended-Thread");
        t1.setPriority(Thread.MAX_PRIORITY); 

        // THREAD USING RUNNABLE 
        Thread t2 = new Thread(group, new MyRunnable(), "Runnable-Thread");
        t2.setPriority(Thread.NORM_PRIORITY); 

        System.out.println("Before Start:");
        System.out.println(t1.getName() + " State: " + t1.getState());
        System.out.println(t2.getName() + " State: " + t2.getState());

        //START THREADS
        t1.start();
        t2.start();

        //CHECK STATES AFTER START
        Thread.sleep(100);  
        System.out.println("After Start:");
        System.out.println(t1.getName() + " State: " + t1.getState());
        System.out.println(t2.getName() + " State: " + t2.getState());

        //WAIT UNTIL THREADS FINISH
        t1.join();
        t2.join();

        System.out.println("After Completion:");
        System.out.println(t1.getName() + " State: " + t1.getState());
        System.out.println(t2.getName() + " State: " + t2.getState());
        System.out.println("Active threads in group: " + group.activeCount());
    }
}