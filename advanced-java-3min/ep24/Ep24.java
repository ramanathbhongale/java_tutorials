public class Ep24 {
    static class Broken {
        static Broken instance;
        int value;

        Broken() {
            instance = this;   // this escapes before value is set
            System.out.println("this escaped early: value = "
                    + instance.value);
            value = 42;
        }
    }

    static class Fixed {
        static Fixed instance;
        final int value;

        Fixed() {
            value = 42;
            instance = this;   // publish after construction
            System.out.println("published after:    value = "
                    + instance.value);
        }
    }

    public static void main(String[] args) {
        new Broken();
        new Fixed();
    }
}
