import java.lang.reflect.Proxy;

public class Ep46 {
    interface Repo {
        String find(int id);
    }

    static class DbRepo implements Repo {
        @Override
        public String find(int id) {
            return "db:" + id;
        }
    }

    public static void main(String[] args) {
        Repo real = new DbRepo();
        System.out.println("direct: result=" + real.find(7) + ", intercepted=false");

        String[] seen = {""};
        Repo proxy = (Repo) Proxy.newProxyInstance(
            Repo.class.getClassLoader(),
            new Class<?>[] { Repo.class },
            (p, method, a) -> {
                seen[0] = method.getName() + "(" + a[0] + ")";
                return method.invoke(real, a);
            });
        String result = proxy.find(7);
        System.out.println("proxy: result=" + result + ", intercepted=" + seen[0]
            + ", isProxy=" + Proxy.isProxyClass(proxy.getClass()));
    }
}
