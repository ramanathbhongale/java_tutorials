package demo;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        Demo.Result result = Demo.run(4, 32, 200);
        Demo.print(result);
        System.out.println();
        System.out.println("The build is green. No exception. Just waiting.");
        System.out.println("Each blocked request holds one OS thread.");
    }
}
