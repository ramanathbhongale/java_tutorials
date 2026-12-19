public class Ep35 {
    static int depth;

    static void recurse() {
        depth++;
        recurse();
    }

    public static void main(String[] args) {
        try {
            recurse();
        } catch (StackOverflowError e) {
            System.out.println("recursive depth: " + depth
                    + " frames, then StackOverflowError");
        }
        long sum = 0;
        for (int i = 0; i < 1_000_000; i++) {
            sum += i;
        }
        System.out.println("iterative: 1000000 steps, sum " + sum
                + ", no overflow");
    }
}
