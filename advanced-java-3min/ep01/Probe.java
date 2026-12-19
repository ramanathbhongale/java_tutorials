public class Ep01 {
    static boolean ready;
    static int answer;

    public static void main(String[] args) throws Exception {
        Thread worker = new Thread(() -> { answer = 42; ready = true; });
        worker.start();
        long deadline = System.nanoTime() + 2_000_000_000L;
        while (!ready && System.nanoTime() < deadline) { }
        System.out.println(ready ? "saw answer " + answer : "timed out: never saw ready");
    }
}
