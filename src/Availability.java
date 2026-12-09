import java.time.LocalDate;

public class Availability {

    private LocalDate fromDate;
    private LocalDate toDate;

    public Availability(LocalDate fromDate, LocalDate toDate) {
        this.fromDate = fromDate;
        this.toDate = toDate;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public LocalDate getToDate() {
        return toDate;
    }

    public boolean coversPeriod(LocalDate from, LocalDate to) {
        return !fromDate.isAfter(from)
                && !toDate.isBefore(to);
    }

    @Override
    public String toString() {
        return fromDate + " til " + toDate;
    }
}

