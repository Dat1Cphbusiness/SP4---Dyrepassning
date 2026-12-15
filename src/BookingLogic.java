import java.time.LocalDate;
import java.util.ArrayList;

public class BookingLogic {

    public Booking createBooking(User owner, User sitter, ArrayList<Pet> pets,
                                 LocalDate from, LocalDate to) {
        if (owner == sitter) {
            return null;                       // man kan ikke booke sig selv
        }

        if (pets == null || pets.isEmpty()) {
            return null;                       // mindst ét dyr
        }

        if (!sitter.isSitter()) {
            return null;
        }

        if (to.isBefore(from)) {
            return null;
        }

        SitterProfile profile = sitter.getSitterProfile();

        for (Pet p : pets) {
            if (!profile.canSit(p.getSpecies())) {
                return null;                   // passeren tager ikke den dyreart
            }
        }

        if (!profile.isAvailable(from, to)) {
            return null;
        }

        long days = to.toEpochDay() - from.toEpochDay() + 1;
        double totalPrice = profile.getPricePerDay() * days;

        Booking booking = new Booking(owner, sitter, pets, from, to, totalPrice);
        profile.addBooking(booking);

        return booking;
    }

    // Alle bookinger hvor brugeren er enten dyreejer eller dyrepasser
    public ArrayList<Booking> getBookingsFor(User user, ArrayList<User> users) {
        ArrayList<Booking> result = new ArrayList<>();

        for (User u : users) {
            if (!u.isSitter()) {
                continue;
            }
            for (Booking booking : u.getSitterProfile().getBookings()) {
                if (booking.getOwner() == user || booking.getSitter() == user) {
                    result.add(booking);
                }
            }
        }

        return result;
    }

    // Sletter en booking. Kun dyreejeren eller dyrepasseren på bookingen må slette den.
    // Perioden bliver automatisk ledig igen, fordi isAvailable() kun kigger på bookinglisten.
    public boolean deleteBooking(Booking booking, User user) {
        if (booking.getOwner() != user && booking.getSitter() != user) {
            return false;
        }

        SitterProfile profile = booking.getSitter().getSitterProfile();
        if (profile == null) {
            return false;
        }

        return profile.removeBooking(booking);
    }
}
