public abstract class Person {
    private final String id;
    private String name;

    protected Person(String id, String name) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID cannot be empty");
        }
        this.id = id;
        setName(name);
    }

    public String getId() { return id; }
    public String getName() { return name; }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = name;
    }

    // Each subclass says what kind of person it is (polymorphism)
    public abstract String getRole();

    @Override
    public String toString() {
        return getRole() + " " + id + ": " + name;
    }
}
