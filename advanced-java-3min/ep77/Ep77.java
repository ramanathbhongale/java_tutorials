import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;

public class Ep77 {
    static final Object A = new Object();
    static final Object B = new Object();

    static void worker(String name, Object first, Object second) {
        Thread t = new Thread(() -> {
            synchronized (first) {
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    return;
                }
                synchronized (second) {
                    System.out.println("  " + name + " finished");
                }
            }
        }, name);
        t.setDaemon(true);
        t.start();
    }

    public static void main(String[] args) throws Exception {
        worker("worker-1", A, B);
        worker("worker-2", B, A);
        Thread.sleep(300);

        ThreadMXBean mx = ManagementFactory.getThreadMXBean();
        long[] ids = mx.findDeadlockedThreads();
        System.out.println("broken: both workers BLOCKED, no exception, no timeout");
        System.out.println("fixed:  findDeadlockedThreads -> "
                + (ids == null ? 0 : ids.length) + " threads in a cycle");

        if (ids != null) {
            for (ThreadInfo info : mx.getThreadInfo(ids, true, true)) {
                System.out.println("  " + info.getThreadName() + " " + info.getThreadState()
                        + " on " + shortName(info.getLockName())
                        + " held by " + info.getLockOwnerName());
                StackTraceElement top = info.getStackTrace()[0];
                System.out.println("    at " + top.getClassName() + "." + top.getMethodName()
                        + " line " + top.getLineNumber());
            }
        }
        System.out.println("fixed:  jcmd " + ProcessHandle.current().pid() + " Thread.print");
    }

    static String shortName(String lock) {
        if (lock == null) {
            return "none";
        }
        int at = lock.indexOf('@');
        return at < 0 ? lock : lock.substring(0, at);
    }
}
