package demo;

import java.util.List;

public class ContractCheck {

    public static void main(String[] args) {
        String spec = OpenApi.generate(Contact.class);
        List<Class<?>> variants = OpenApi.variants(Contact.class);

        long refs = spec.lines()
                .filter(line -> line.trim().startsWith("- $ref: '#/components/schemas/"))
                .count();
        if (refs != variants.size()) {
            throw new AssertionError("expected " + variants.size() + " oneOf refs, found " + refs);
        }
        for (Class<?> variant : variants) {
            String ref = "- $ref: '#/components/schemas/" + variant.getSimpleName() + "'";
            if (!spec.contains(ref)) {
                throw new AssertionError("missing variant: " + variant.getSimpleName());
            }
        }
        if (spec.contains("default:")) {
            throw new AssertionError("sealed contract must not need a default");
        }
        System.out.println("contract check passed: " + refs + " variants");
    }
}
