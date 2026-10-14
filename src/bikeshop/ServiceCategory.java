package bikeshop;

import java.util.Locale;

final class ServiceCategory {
    private final String name;

    ServiceCategory(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Service category is required.");
        }
        this.name = name.strip();
    }

    String name() {
        return name;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ServiceCategory category
                && name.toLowerCase(Locale.ROOT).equals(category.name.toLowerCase(Locale.ROOT));
    }

    @Override
    public int hashCode() {
        return name.toLowerCase(Locale.ROOT).hashCode();
    }

    @Override
    public String toString() {
        return name;
    }
}
