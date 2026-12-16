import java.time.LocalDate;
import java.util.ArrayList;

public class SitterProfile {

    private double pricePerDay;
    private ArrayList<String> species;
    private String description;
    private String area;

    private ArrayList<Availability> availabilities;
    private ArrayList<Booking> bookings;

    public SitterProfile(double pricePerDay, ArrayList<String> species, String description, String area) {
        this.pricePerDay = pricePerDay;
        this.species = new ArrayList<>(species);
        this.description = description;
        this.area = area;
        this.availabilities = new ArrayList<>();
        this.bookings = new ArrayList<>();
    }

    public double getPricePerDay() {
        return pricePerDay;
    }

    public ArrayList<String> getSpecies() {
        return new ArrayList<>(species);
    }

    public String getDescription() {
        return description;
    }

    public String getArea() {
        return area;
    }

    public ArrayList<Availability> getAvailabilities() {
        return new ArrayList<>(availabilities);
    }

    public ArrayList<Booking> getBookings() {
        return new ArrayList<>(bookings);
    }

    public void updateProfile(double pricePerDay, ArrayList<String> species, String description, String area) {
        this.pricePerDay = pricePerDay;
        this.species = new ArrayList<>(species);
        this.description = description;
        this.area = area;
    }

    public void addAvailability(Availability availability) {
        availabilities.add(availability);
    }

    public boolean canSit(String animalSpecies) {
        for (String acceptedSpecies : species) {
            if (acceptedSpecies.equalsIgnoreCase(animalSpecies)) {
                return true;
            }
        }
        return false;
    }

    public boolean isAvailable(LocalDate from, LocalDate to) {
        boolean hasAvailablePeriod = false;
        for (Availability availability : availabilities) {
            if (availability.coversPeriod(from, to)) {
                hasAvailablePeriod = true;
                break;
            }
        }
        if (!hasAvailablePeriod) {
            return false;
        }
        for (Booking booking : bookings) {
            boolean overlaps =
                    !from.isAfter(booking.getToDate())
                            && !to.isBefore(booking.getFromDate());
            if (overlaps) {
                return false;
            }
        }
        return true;
    }

    public void addBooking(Booking booking) {
        bookings.add(booking);
    }

    public boolean removeBooking(Booking booking) {
        return bookings.remove(booking);
    }
}

