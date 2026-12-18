public abstract class Person implements Identifiable {
    private final String id;
    private final String name;

    protected Person(String id, String name) {
        this.id = require(id);
        this.name = require(name);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    static String require(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Value cannot be blank");
        }

        return value.trim();
    }
}
