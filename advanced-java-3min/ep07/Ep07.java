public class Ep07 {
    static String runWithIf() throws Exception {
        Object lock = new Object();
        boolean[] ready = {false};
        String[] result = {"none"};
        Thread waiter = new Thread(() -> {
            synchronized (lock) {
                try {
                    if (!ready[0]) lock.wait(2000);
                    result[0] = "proceeded, ready=" + ready[0];
                } catch (InterruptedException e) { }
            }
        });
        waiter.start();
        Thread.sleep(100);
        synchronized (lock) { lock.notifyAll(); }
        waiter.join();
        return result[0];
    }

    static String runWithWhile() throws Exception {
        Object lock = new Object();
        boolean[] ready = {false};
        String[] result = {"none"};
        Thread waiter = new Thread(() -> {
            synchronized (lock) {
                try {
                    while (!ready[0]) lock.wait(2000);
                    result[0] = "proceeded, ready=" + ready[0];
                } catch (InterruptedException e) { }
            }
        });
        waiter.start();
        Thread.sleep(100);
        synchronized (lock) { lock.notifyAll(); }
        Thread.sleep(100);
        synchronized (lock) { ready[0] = true; lock.notifyAll(); }
        waiter.join();
        return result[0];
    }

    public static void main(String[] args) throws Exception {
        System.out.println("if    wakeup: " + runWithIf());
        System.out.println("while wakeup: " + runWithWhile());
    }
}
