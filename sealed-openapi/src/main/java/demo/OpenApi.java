package demo;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class OpenApi {

    private OpenApi() {
    }

    public static List<Class<?>> variants(Class<?> root) {
        List<Class<?>> variants = new ArrayList<>();
        collect(root, variants);
        variants.sort(Comparator.comparing(Class::getSimpleName));
        return variants;
    }

    private static void collect(Class<?> type, List<Class<?>> variants) {
        if (type.isSealed()) {
            for (Class<?> permitted : type.getPermittedSubclasses()) {
                collect(permitted, variants);
            }
        } else if (type.isRecord()) {
            variants.add(type);
        } else {
            throw new IllegalArgumentException(
                    "not a sealed tree of records: " + type.getName());
        }
    }

    public static String generate(Class<?> root) {
        if (!root.isInterface() || !root.isSealed()) {
            throw new IllegalArgumentException(
                    "root must be a sealed interface: " + root.getName());
        }

        List<Class<?>> variants = variants(root);
        StringBuilder yaml = new StringBuilder();
        yaml.append("openapi: 3.1.0\n");
        yaml.append("info:\n");
        yaml.append("  title: Contact API\n");
        yaml.append("  version: 1.0.0\n");
        yaml.append("paths:\n");
        yaml.append("  /contacts:\n");
        yaml.append("    post:\n");
        yaml.append("      operationId: addContact\n");
        yaml.append("      requestBody:\n");
        yaml.append("        required: true\n");
        yaml.append("        content:\n");
        yaml.append("          application/json:\n");
        yaml.append("            schema:\n");
        yaml.append("              $ref: '#/components/schemas/")
                .append(root.getSimpleName()).append("'\n");
        yaml.append("      responses:\n");
        yaml.append("        '204':\n");
        yaml.append("          description: Contact accepted\n");
        yaml.append("components:\n");
        yaml.append("  schemas:\n");
        yaml.append("    ").append(root.getSimpleName()).append(":\n");
        yaml.append("      oneOf:\n");
        for (Class<?> variant : variants) {
            yaml.append("        - $ref: '#/components/schemas/")
                    .append(variant.getSimpleName()).append("'\n");
        }

        for (Class<?> variant : variants) {
            yaml.append("    ").append(variant.getSimpleName()).append(":\n");
            yaml.append("      type: object\n");
            yaml.append("      additionalProperties: false\n");
            yaml.append("      required:\n");
            for (RecordComponent component : variant.getRecordComponents()) {
                yaml.append("        - ").append(component.getName()).append("\n");
            }
            yaml.append("      properties:\n");
            for (RecordComponent component : variant.getRecordComponents()) {
                yaml.append("        ").append(component.getName()).append(":\n");
                yaml.append("          type: ")
                        .append(scalarType(component.getType())).append("\n");
                ApiPattern pattern = component.getAnnotation(ApiPattern.class);
                if (pattern != null) {
                    yaml.append("          pattern: '")
                            .append(pattern.value().replace("'", "''")).append("'\n");
                }
            }
        }
        return yaml.toString();
    }

    private static String scalarType(Class<?> type) {
        if (type == String.class || type == char.class || type == Character.class) {
            return "string";
        }
        if (type == int.class || type == Integer.class || type == long.class
                || type == Long.class || type == short.class || type == Short.class) {
            return "integer";
        }
        if (type == double.class || type == Double.class || type == float.class
                || type == Float.class) {
            return "number";
        }
        if (type == boolean.class || type == Boolean.class) {
            return "boolean";
        }
        throw new IllegalArgumentException("unsupported record component: " + type.getName());
    }
}
