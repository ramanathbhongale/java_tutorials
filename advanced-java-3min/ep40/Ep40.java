public class Ep40 {
    static int eagerRuns;
    static int lazyRuns;

    static class Eager {
        static {
            eagerRuns++;
        }
    }

    static class Lazy {
        static int VALUE = 42;

        static {
            lazyRuns++;
        }
    }

    public static void main(String[] args) throws Exception {
        Class.forName("Ep40$Eager");
        System.out.println("forName(name): Eager <clinit> runs=" + eagerRuns);

        Class.forName("Ep40$Lazy", false, Ep40.class.getClassLoader());
        System.out.println("forName(name,false,loader): Lazy <clinit> runs=" + lazyRuns);

        int value = Lazy.VALUE;
        System.out.println("first active use: Lazy <clinit> runs=" + lazyRuns
            + ", value=" + value);
    }
}
