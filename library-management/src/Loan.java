import java.time.LocalDate;

public final class Loan implements Identifiable {
    private final String id;
    private final String bookId;
    private final String memberId;
    private final LocalDate borrowedOn;
    private final LocalDate dueOn;
    private LocalDate returnedOn;

    public Loan(
        String id,
        String bookId,
        String memberId,
        LocalDate borrowedOn,
        LocalDate dueOn,
        LocalDate returnedOn
    ) {
        this.id = Person.require(id);
        this.bookId = Person.require(bookId);
        this.memberId = Person.require(memberId);

        if (
            borrowedOn == null
            || dueOn == null
            || dueOn.isBefore(borrowedOn)
        ) {
            throw new IllegalArgumentException("Invalid loan dates");
        }

        if (returnedOn != null && returnedOn.isBefore(borrowedOn)) {
            throw new IllegalArgumentException("Invalid return date");
        }

        this.borrowedOn = borrowedOn;
        this.dueOn = dueOn;
        this.returnedOn = returnedOn;
    }

    public String getId() {
        return id;
    }

    public String getBookId() {
        return bookId;
    }

    public String getMemberId() {
        return memberId;
    }

    public LocalDate getBorrowedOn() {
        return borrowedOn;
    }

    public LocalDate getDueOn() {
        return dueOn;
    }

    public LocalDate getReturnedOn() {
        return returnedOn;
    }

    public boolean isActive() {
        return returnedOn == null;
    }

    public void markReturned(LocalDate date) {
        if (!isActive() || date.isBefore(borrowedOn)) {
            throw new IllegalArgumentException(
                "Loan already returned or invalid date"
            );
        }

        returnedOn = date;
    }
}
