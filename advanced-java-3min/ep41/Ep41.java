public class Ep41 {
    static class SelfFirstLoader extends ClassLoader {
        SelfFirstLoader(ClassLoader parent) {
            super(parent);
        }

        Class<?> findDirect(String name) throws ClassNotFoundException {
            return findClass(name);
        }
    }

    public static void main(String[] args) throws Exception {
        ClassLoader app = ClassLoader.getSystemClassLoader();
        ClassLoader platform = app.getParent();
        System.out.println("chain: " + app.getName() + " -> " + platform.getName()
            + " -> bootstrap");

        SelfFirstLoader self = new SelfFirstLoader(app);
        try {
            self.findDirect("java.lang.String");
            System.out.println("self-only findClass(java.lang.String): found");
        } catch (ClassNotFoundException e) {
            System.out.println("self-only findClass(java.lang.String): ClassNotFoundException");
        }

        Class<?> string = app.loadClass("java.lang.String");
        String loader = string.getClassLoader() == null
            ? "bootstrap" : string.getClassLoader().getName();
        System.out.println("parent-first loadClass(java.lang.String): " + loader);
    }
}
