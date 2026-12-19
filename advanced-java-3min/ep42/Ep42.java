import java.lang.module.ModuleDescriptor;

public class Ep42 {
    public static void main(String[] args) {
        Module own = Ep42.class.getModule();
        System.out.println("classpath: Ep42 named=" + own.isNamed()
            + ", descriptor=" + own.getDescriptor());

        Module sql = ModuleLayer.boot().findModule("java.sql").orElseThrow();
        ModuleDescriptor d = sql.getDescriptor();
        System.out.println("module path: java.sql named=" + sql.isNamed()
            + ", requires=" + d.requires().size() + ", exports=" + d.exports().size());
    }
}
