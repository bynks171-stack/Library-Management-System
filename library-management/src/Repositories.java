import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Map;

public final class Repositories {
    private Repositories() {}

    private static String field(String key, String value) {
        return Json.quote(key) + ":" + Json.quote(value);
    }

    public static JsonRepository<Book> books(Path path) throws IOException {
        return new JsonRepository<>(
            path,
            m -> new Book(
                Json.string(m, "id"),
                Json.string(m, "title"),
                Json.string(m, "author"),
                Json.integer(m, "copies")
            ),
            b -> "{"
                + field("id", b.getId())
                + "," + field("title", b.getTitle())
                + "," + field("author", b.getAuthor())
                + ",\"copies\":" + b.getCopies()
                + "}"
        );
    }

    public static JsonRepository<Member> members(Path path) throws IOException {
        return new JsonRepository<>(
            path,
            m -> new Member(
                Json.string(m, "id"),
                Json.string(m, "name"),
                Json.string(m, "email")
            ),
            m -> "{"
                + field("id", m.getId())
                + "," + field("name", m.getName())
                + "," + field("email", m.getEmail())
                + "}"
        );
    }

    public static JsonRepository<Loan> loans(Path path) throws IOException {
        return new JsonRepository<>(
            path,
            m -> new Loan(
                Json.string(m, "id"),
                Json.string(m, "bookId"),
                Json.string(m, "memberId"),
                LocalDate.parse(Json.string(m, "borrowedOn")),
                LocalDate.parse(Json.string(m, "dueOn")),
                m.get("returnedOn") == null
                    ? null
                    : LocalDate.parse(Json.string(m, "returnedOn"))
            ),
            l -> "{"
                + field("id", l.getId())
                + "," + field("bookId", l.getBookId())
                + "," + field("memberId", l.getMemberId())
                + "," + field(
                    "borrowedOn",
                    l.getBorrowedOn().toString()
                )
                + "," + field("dueOn", l.getDueOn().toString())
                + ",\"returnedOn\":"
                + (
                    l.getReturnedOn() == null
                        ? "null"
                        : Json.quote(l.getReturnedOn().toString())
                )
                + "}"
        );
    }
}
