import java.lang.reflect.Field;

public class Ep43 {
    public static void main(String[] args) {
        Module base = String.class.getModule();
        Module app = Ep43.class.getModule();
        System.out.println("java.base: exported=" + base.isExported("java.lang")
            + ", opens java.lang to app=" + base.isOpen("java.lang", app));

        try {
            Field value = String.class.getDeclaredField("value");
            value.setAccessible(true);
            System.out.println("reflection into String.value: allowed");
        } catch (Exception e) {
            System.out.println("reflection into String.value: "
                + e.getClass().getSimpleName());
        }

        String text = "hello";
        System.out.println("exported API: \"hello\".length()=" + text.length());
    }
}
