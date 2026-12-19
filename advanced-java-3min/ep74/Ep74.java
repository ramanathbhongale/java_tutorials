import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Ep74 {
    static class Gadget implements Serializable {
        private static final long serialVersionUID = 1L;
        String name = "gadget";

        private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
            in.defaultReadObject();
            System.out.println("  readObject() ran for " + name);
        }
    }

    static byte[] payload() throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(new Gadget());
        }
        return bos.toByteArray();
    }

    static String read(byte[] data, ObjectInputFilter filter) {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(data))) {
            if (filter != null) {
                in.setObjectInputFilter(filter);
            }
            Object o = in.readObject();
            return "accepted " + o.getClass().getSimpleName();
        } catch (Exception e) {
            return e.getClass().getSimpleName() + ": " + e.getMessage();
        }
    }

    public static void main(String[] args) throws Exception {
        byte[] data = payload();
        System.out.println("stream bytes: " + data.length);

        System.out.println("broken: no filter -> " + read(data, null));

        ObjectInputFilter deny = info -> info.serialClass() == Gadget.class
                ? ObjectInputFilter.Status.REJECTED
                : ObjectInputFilter.Status.UNDECIDED;
        System.out.println("fixed:  filter -> " + read(data, deny));

        ObjectInputFilter.Config.setSerialFilter(deny);
        System.out.println("fixed:  process wide filter -> " + read(data, null));
        System.out.println("fixed:  filter ran before the class was instantiated");
    }
}
