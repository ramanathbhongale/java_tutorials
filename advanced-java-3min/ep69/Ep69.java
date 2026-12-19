import java.util.List;

public class Ep69 {
    static final List<Integer> LTS = List.of(8, 11, 17, 21, 25);

    // Since JDK 17: one LTS every four releases, so every two years.
    static boolean isLts(int feature) {
        return feature == 8 || feature == 11
                || (feature >= 17 && (feature - 17) % 4 == 0);
    }

    public static void main(String[] args) {
        int feature = Runtime.version().feature();

        System.out.println("broken: every release treated as LTS");
        for (int f = 22; f <= 25; f++) {
            System.out.println("  " + f + " is LTS? " + isLts(f));
        }

        System.out.println("fixed:  LTS list " + LTS);
        System.out.println("fixed:  this JVM " + Runtime.version()
                + " feature " + feature + " LTS " + isLts(feature));
        System.out.println("count:  4 releases from 21 to 25, 3 of them non-LTS");
    }
}
