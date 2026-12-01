package demo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

public class ApiContract {

    public static void main(String[] args) throws Exception {
        String spec = OpenApi.generate(Contact.class);
        Path target = Path.of(args.length == 0 ? "openapi.yaml" : args[0]);
        Files.writeString(target, spec);

        String names = OpenApi.variants(Contact.class).stream()
                .map(Class::getSimpleName)
                .collect(Collectors.joining(", "));
        System.out.println("wrote " + target.toAbsolutePath());
        System.out.println("variants: " + names);
    }
}
