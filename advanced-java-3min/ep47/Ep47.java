import java.lang.annotation.*;
import java.lang.reflect.*;

public class Ep47 {
    @Retention(RetentionPolicy.SOURCE) @interface SourceOnly {}
    @Retention(RetentionPolicy.CLASS)  @interface ClassOnly {}
    @Retention(RetentionPolicy.RUNTIME) @interface RuntimeVisible {}

    @SourceOnly @ClassOnly @RuntimeVisible
    static class Demo {}

    public static void main(String[] args) {
        Annotation[] found = Demo.class.getAnnotations();
        System.out.println("reflection sees: " + found.length + " annotation(s)");
        System.out.println("RUNTIME present: " +
            (Demo.class.getAnnotation(RuntimeVisible.class) != null));
        System.out.println("SOURCE visible:  " +
            (Demo.class.getAnnotation(SourceOnly.class) != null));
        System.out.println("CLASS visible:   " +
            (Demo.class.getAnnotation(ClassOnly.class) != null));
    }
}
