import java.time.LocalDate;
import java.util.*;

public final class LibraryService {
    private final Repository<Book> books;
    private final Repository<Member> members;
    private final Repository<Loan> loans;
    private final FinePolicy policy;

    public LibraryService(
        Repository<Book> books,
        Repository<Member> members,
        Repository<Loan> loans,
        FinePolicy policy
    ) {
        this.books = books;
        this.members = members;
        this.loans = loans;
        this.policy = policy;
    }

    public void addBook(Book b) {
        if (books.findById(b.getId()).isPresent()) {
            throw new IllegalArgumentException("Book ID already exists");
        }

        books.save(b);
    }

    public Member register(String name, String email) {
        Member m = MemberFactory.create(name, email);
        members.save(m);
        return m;
    }

    public List<Book> books() {
        return books.findAll();
    }

    public List<Member> members() {
        return members.findAll();
    }

    public List<Loan> loans() {
        return loans.findAll();
    }

    public List<Book> search(String text) {
        String q = text.toLowerCase(Locale.ROOT);

        return books.findAll().stream()
            .filter(
                b -> b.getTitle().toLowerCase(Locale.ROOT).contains(q)
                    || b.getAuthor().toLowerCase(Locale.ROOT).contains(q)
            )
            .toList();
    }

    public int available(String bookId) {
        Book book = books.findById(bookId)
            .orElseThrow(
                () -> new IllegalArgumentException("Book not found")
            );
        long used = loans.findAll().stream()
            .filter(
                l -> l.isActive() && l.getBookId().equals(bookId)
            )
            .count();

        return Math.toIntExact(book.getCopies() - used);
    }

    public Loan borrow(String bookId, String memberId, LocalDate today) {
        if (members.findById(memberId).isEmpty()) {
            throw new IllegalArgumentException("Member not found");
        }

        if (available(bookId) <= 0) {
            throw new IllegalArgumentException("No copies available");
        }

        Loan loan = new Loan(
            UUID.randomUUID().toString(),
            bookId,
            memberId,
            today,
            today.plusDays(14),
            null
        );
        loans.save(loan);

        return loan;
    }

    public long returnBook(String loanId, LocalDate today) {
        Loan loan = loans.findById(loanId)
            .orElseThrow(
                () -> new IllegalArgumentException("Loan not found")
            );

        loan.markReturned(today);
        loans.save(loan);

        return policy.calculatePence(loan, today);
    }

    public long accruedFines(String memberId, LocalDate today) {
        if (members.findById(memberId).isEmpty()) {
            throw new IllegalArgumentException("Member not found");
        }

        return loans.findAll().stream()
            .filter(l -> l.getMemberId().equals(memberId))
            .mapToLong(l -> policy.calculatePence(l, today))
            .sum();
    }
}
