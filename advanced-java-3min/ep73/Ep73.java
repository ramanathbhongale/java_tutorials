import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.lang.reflect.Field;

public class Ep73 {
    static class Box {
        long value = 0x1122334455667788L;
    }

    @SuppressWarnings({"removal", "deprecation"})
    public static void main(String[] args) throws Exception {
        try {
            sun.misc.Unsafe.getUnsafe();
        } catch (SecurityException e) {
            System.out.println("broken: Unsafe.getUnsafe() -> SecurityException");
        }

        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        sun.misc.Unsafe unsafe = (sun.misc.Unsafe) f.get(null);
        long offset = unsafe.objectFieldOffset(Box.class.getDeclaredField("value"));

        Box box = new Box();
        unsafe.putInt(box, offset, 0xDEADBEEF);
        System.out.println("broken: int written into a long field -> 0x"
                + Long.toHexString(box.value));

        VarHandle vh = MethodHandles.privateLookupIn(Box.class, MethodHandles.lookup())
                .findVarHandle(Box.class, "value", long.class);
        box.value = 0x1122334455667788L;
        vh.set(box, 0x1122334455667788L);
        System.out.println("fixed:  VarHandle set -> 0x" + Long.toHexString((long) vh.get(box)));
        System.out.println("fixed:  no offset math, type checked at link time");
        System.out.println("status: memory access methods deprecated for removal in 23 (JEP 471)");
    }
}
