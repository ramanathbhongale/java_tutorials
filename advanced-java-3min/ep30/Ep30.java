import java.lang.ref.WeakReference;

public class Ep30 {
    static Object root;

    public static void main(String[] args) throws Exception {
        Object obj = new Object();
        root = obj;
        WeakReference<Object> ref = new WeakReference<>(obj);
        obj = null;

        System.gc();
        Thread.sleep(50);
        System.out.println("static root holds object: " + (ref.get() != null));

        root = null;
        for (int i = 0; i < 20 && ref.get() != null; i++) {
            System.gc();
            Thread.sleep(20);
        }
        System.out.println("root cleared, weak ref: "
                + (ref.get() == null ? "collected" : "still alive"));
    }
}
