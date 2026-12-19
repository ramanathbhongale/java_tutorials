public class Ep51 {
    public static void main(String[] args) {
        Object o = new Object();
        int h1 = System.identityHashCode(o);
        int h2 = System.identityHashCode(o);
        int[] array = new int[3];
        System.out.println("identityHash stable: " + (h1 == h2) + " (" + h1 + ")");
        System.out.println("class pointer resolves: " + o.getClass().getName());
        System.out.println("array length in header: " + array.length);
        System.out.println("layout on 64-bit with compressed oops:");
        System.out.println("mark word 8 bytes + class pointer 4 bytes");
        System.out.println("array header adds 4-byte length: 16 bytes");
    }
}
