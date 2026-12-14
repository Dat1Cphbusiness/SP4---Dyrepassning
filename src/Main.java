import java.time.LocalDate;
import java.util.ArrayList;

public class Main {
    private static final TextUI ui = new TextUI();
    private static final FileIO io = new FileIO();
    private static UserLogic userLogic;
    private static SearchLogic searchLogic;
    private static BookingLogic bookingLogic;

    public static void main(String[] args) {
        ArrayList<User> users = io.loadUsers();
        userLogic = new UserLogic(users);
        searchLogic = new SearchLogic(userLogic);
        bookingLogic = new BookingLogic();

        System.out.println("Indlæste " + users.size() + " brugere.".replace("brugere", "brugere"));
    }

}

