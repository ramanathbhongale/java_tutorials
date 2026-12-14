package io.learning.jvmai.ep03;

import java.util.Map;

/**
 * What the service actually needs, as a record. The record is the contract:
 * three fields, two of them required, one of them a number.
 */
public record Invoice(String id, String sku, int quantity) {

    public Invoice {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id is required");
        }
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("sku is required");
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("quantity must be at least 1, got " + quantity);
        }
    }

    /** Reads the reply, then validates it against the record, in that order. */
    public static Invoice parse(String reply) {
        Map<String, String> fields = FlatJson.read(reply);
        String id = fields.get("id");
        String sku = fields.get("sku");
        String quantity = fields.get("quantity");
        if (quantity == null) {
            throw new IllegalArgumentException("quantity is missing");
        }
        int count;
        try {
            count = Integer.parseInt(quantity.trim());
        } catch (NumberFormatException failure) {
            throw new IllegalArgumentException("quantity is not a number: " + quantity);
        }
        return new Invoice(id, sku, count);
    }
}
