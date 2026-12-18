public final class Book implements Identifiable {
    private final String id;
    private final String title;
    private final String author;
    private final int copies;

    public Book(String id, String title, String author, int copies) {
        this.id = Person.require(id);
        this.title = Person.require(title);
        this.author = Person.require(author);

        if (copies < 0) {
            throw new IllegalArgumentException("Copies cannot be negative");
        }

        this.copies = copies;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getCopies() {
        return copies;
    }

    @Override
    public String toString() {
        return id + " | " + title + " by " + author + " | total: " + copies;
    }
}
