import java.util.UUID;

public final class MemberFactory {
    private MemberFactory() {}

    public static Member create(String name, String email) {
        return new Member(UUID.randomUUID().toString(), name, email);
    }
}
