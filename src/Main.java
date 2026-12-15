import java.util.ArrayList;

public class Main {

    public static void main(String[] args) {
        FileIO fileIO = new FileIO();
        ArrayList<User> users = fileIO.loadUsers();

        UserLogic userLogic = new UserLogic(users);
        SearchLogic searchLogic = new SearchLogic(userLogic);
        BookingLogic bookingLogic = new BookingLogic();

        TextUI ui = new TextUI(userLogic, searchLogic, bookingLogic, fileIO);
        ui.showMenu();
    }
}