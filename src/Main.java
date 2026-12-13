import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;

public class Main {

    public void main (String[] args) {

            TextUI ui = new TextUI();
            FileIO io = new FileIO();
            ArrayList<User> users = io.loadUsers();
            UserLogic UserLogic = new UserLogic(users);
            SearchLogic searchLogic = new SearchLogic(UserLogic);
            BookingLogic bookingLogic = new BookingLogic();

// indlæs CSV filerne





            // ... menuerne kommer herefter



        }

    }



// Lav Main
// Præsentation skal der være styr på
// GUI??
// RET FEJL og finpuds
