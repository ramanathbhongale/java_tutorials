import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Phaser;

public class Ep23 {
    public static void main(String[] args) {
        List<String> log = Collections.synchronizedList(new ArrayList<>());
        Phaser phaser = new Phaser(1) { // main thread is the first party
            @Override
            protected boolean onAdvance(int phase, int parties) {
                if (parties == 0) {
                    return true; // last party left: let the phaser terminate
                }
                log.add("phase " + phase + ": " + parties + " parties");
                return false;
            }
        };

        Thread workerA = new Thread(() -> {
            for (int i = 0; i < 3; i++) {
                phaser.arriveAndAwaitAdvance();
            }
            phaser.arriveAndDeregister();
        });
        Thread workerB = new Thread(() -> {
            for (int i = 0; i < 2; i++) {
                phaser.arriveAndAwaitAdvance();
            }
            phaser.arriveAndDeregister(); // drops out after phase 1
        });
        phaser.register();
        phaser.register();
        int startParties = phaser.getRegisteredParties();
        workerA.start();
        workerB.start();

        for (int i = 0; i < 3; i++) {
            phaser.arriveAndAwaitAdvance();
        }
        phaser.arriveAndDeregister(); // main leaves too
        try {
            workerA.join();
            workerB.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("start: " + startParties + " parties registered");
        synchronized (log) {
            for (String line : log) {
                System.out.println(line);
            }
        }
        System.out.println("end: " + phaser.getRegisteredParties()
                + " parties, terminated=" + phaser.isTerminated());
    }
}
