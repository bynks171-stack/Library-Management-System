public final class Member extends Person {
    private final String email;

    public Member(String id, String name, String email) {
        super(id, name);
        this.email = require(email);

        if (!this.email.contains("@")) {
            throw new IllegalArgumentException("Email must contain @");
        }
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String toString() {
        return getId() + " | " + getName() + " | " + email;
    }
}
