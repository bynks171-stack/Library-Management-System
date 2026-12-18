import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class DailyFinePolicy implements FinePolicy {
    private final long pencePerDay;

    public DailyFinePolicy(long pencePerDay) {
        if (pencePerDay < 0) {
            throw new IllegalArgumentException("Negative rate");
        }

        this.pencePerDay = pencePerDay;
    }

    public long calculatePence(Loan loan, LocalDate date) {
        LocalDate end = loan.isActive() ? date : loan.getReturnedOn();

        return Math.multiplyExact(
            Math.max(
                0,
                ChronoUnit.DAYS.between(loan.getDueOn(), end)
            ),
            pencePerDay
        );
    }
}
