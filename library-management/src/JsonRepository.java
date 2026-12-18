import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.util.*;
import java.util.function.Function;

public final class JsonRepository<T extends Identifiable> implements Repository<T> {
    private final Path path;
    private final Function<Map<String,Object>,T> decoder;
    private final Function<T,String> encoder;
    private final Map<String,T> entries = new LinkedHashMap<>();

    public JsonRepository(
        Path path,
        Function<Map<String, Object>, T> decoder,
        Function<T, String> encoder
    ) throws IOException {
        this.path = path;
        this.decoder = decoder;
        this.encoder = encoder;

        if (Files.exists(path)) {
            try {
                Object value = Json.parse(Files.readString(path, StandardCharsets.UTF_8));

                if (!(value instanceof List<?> list)) {
                    throw new IllegalArgumentException("Expected JSON array");
                }

                for (Object row : list) {
                    T item = decoder.apply(Json.object(row));

                    if (entries.putIfAbsent(item.getId(), item) != null) {
                        throw new IllegalArgumentException("Duplicate ID");
                    }
                }
            } catch (RuntimeException e) {
                throw new IOException(
                    "Invalid data in " + path + ": " + e.getMessage(),
                    e
                );
            }
        }
    }

    public void save(T item) {
        entries.put(item.getId(), item);
    }

    public Optional<T> findById(String id) {
        return Optional.ofNullable(entries.get(id));
    }

    public List<T> findAll() {
        return new ArrayList<>(entries.values());
    }

    public void flush() throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        Files.createDirectories(parent);

        StringJoiner joiner =
            new StringJoiner(",\n  ", "[\n  ", "\n]\n");

        for (T entry : entries.values()) {
            joiner.add(encoder.apply(entry));
        }

        Path temp = Files.createTempFile(parent, "library-", ".tmp");

        try {
            Files.writeString(temp, joiner.toString(), StandardCharsets.UTF_8);

            try {
                Files.move(
                    temp,
                    path,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(
                    temp,
                    path,
                    StandardCopyOption.REPLACE_EXISTING
                );
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
