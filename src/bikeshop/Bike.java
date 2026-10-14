package bikeshop;

import java.util.Locale;

final class Bike {
    private final String tag;
    private final String description;

    Bike(String tag, String description) {
        if (tag == null || tag.isBlank()) {
            throw new IllegalArgumentException("Bike tag is required.");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Bike description is required.");
        }

        this.tag = tag.strip().toUpperCase(Locale.ROOT);
        this.description = description.strip();
    }

    String tag() {
        return tag;
    }

    String description() {
        return description;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Bike bike && tag.equals(bike.tag);
    }

    @Override
    public int hashCode() {
        return tag.hashCode();
    }

    @Override
    public String toString() {
        return tag + " (" + description + ")";
    }
}
