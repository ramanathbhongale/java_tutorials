package demo;

public class ContactBook {

    static String label(Contact contact) {
        return switch (contact) {
            case Email email -> "email " + email.address();
            case Phone phone -> "phone " + phone.number();
            case PostalAddress address -> "address " + address.city() + ", " + address.country();
        };
    }

    public static void main(String[] args) {
        Contact[] contacts = {
                new Email("raman@example.com"),
                new Phone("+491701234567"),
                new PostalAddress("Main Street 1", "Berlin", "DE")
        };
        for (Contact contact : contacts) {
            System.out.println(label(contact));
        }
    }
}
