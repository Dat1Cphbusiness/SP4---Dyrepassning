import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;

public class GuiMain {

    // Navnene på de to "sider" i vinduet
    private static final String START_SCREEN = "start";
    private static final String MENU_SCREEN = "menu";

    private final FileIO fileIO;
    private final UserLogic userLogic;

    private JFrame frame;
    private CardLayout cards;
    private JPanel root;
    private JTextArea messageArea;

    public GuiMain() {
        fileIO = new FileIO();
        ArrayList<User> users = fileIO.loadUsers();
        userLogic = new UserLogic(users);
    }

    public static void main(String[] args) {
        // Swing skal altid startes på "event-tråden"
        SwingUtilities.invokeLater(() -> new GuiMain().createWindow());
    }

    private void createWindow() {
        frame = new JFrame("Dyrepasning");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setSize(520, 380);
        frame.setLocationRelativeTo(null); // midt på skærmen

        // Hvis man lukker vinduet med X, skal vi stadig gemme
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                quit();
            }
        });

        cards = new CardLayout();
        root = new JPanel(cards);
        root.add(buildStartScreen(), START_SCREEN);
        root.add(buildMenuScreen(), MENU_SCREEN);

        frame.setContentPane(root);
        frame.setVisible(true);

        cards.show(root, START_SCREEN);
    }

    // ---------- Side 1: startskærm (kun mus) ----------

    private JPanel buildStartScreen() {
        JPanel panel = new JPanel(new GridBagLayout());

        JLabel title = new JLabel("DYREPASNING", SwingConstants.CENTER);
        title.setFont(new Font(Font.MONOSPACED, Font.BOLD, 28));

        JLabel subtitle = new JLabel(
                "Find en passer til dit kæledyr, eller bliv passer selv",
                SwingConstants.CENTER);

        JButton startButton = new JButton("Start");
        startButton.setFont(new Font(Font.MONOSPACED, Font.BOLD, 18));

        // Gør at Enter/mellemrum IKKE kan trykke knappen - kun musen virker
        startButton.setFocusable(false);

        startButton.addActionListener(e -> showMenu());

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(10, 10, 10, 10);

        c.gridy = 0;
        panel.add(title, c);
        c.gridy = 1;
        panel.add(subtitle, c);
        c.gridy = 2;
        c.insets = new Insets(30, 10, 10, 10);
        panel.add(startButton, c);

        return panel;
    }

    // ---------- Side 2: hovedmenu (tal-taster) ----------

    private JPanel buildMenuScreen() {
        JPanel panel = new JPanel(new BorderLayout());

        messageArea = new JTextArea();
        messageArea.setEditable(false);
        messageArea.setFocusable(false);
        messageArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
        messageArea.setMargin(new Insets(15, 15, 15, 15));
        messageArea.setText(menuText(""));

        panel.add(messageArea, BorderLayout.CENTER);

        // Tastaturgenveje: tast 1, 2 og 0 (både almindelige tal og numpad)
        bindKey(panel, "1", () -> choose(1));
        bindKey(panel, "2", () -> choose(2));
        bindKey(panel, "0", () -> choose(0));
        bindKey(panel, "NUMPAD1", () -> choose(1));
        bindKey(panel, "NUMPAD2", () -> choose(2));
        bindKey(panel, "NUMPAD0", () -> choose(0));

        return panel;
    }

    private String menuText(String message) {
        return "===== DYREPASNING =====\n"
                + "1. Opret bruger\n"
                + "2. Log ind\n"
                + "0. Afslut\n"
                + "\nTryk på et tal på tastaturet.\n"
                + "\n" + message;
    }

    private void showMenu() {
        cards.show(root, MENU_SCREEN);
        // Panelet skal have fokus for at modtage tastetryk
        for (Component comp : root.getComponents()) {
            if (comp.isVisible()) {
                comp.requestFocusInWindow();
            }
        }
    }

    private void choose(int choice) {
        switch (choice) {
            case 1:
                messageArea.setText(menuText("Opret bruger: kommer snart."));
                break;
            case 2:
                messageArea.setText(menuText("Log ind: kommer snart."));
                break;
            case 0:
                quit();
                break;
        }
    }

    private void quit() {
        fileIO.saveUsers(userLogic.getUsers());
        frame.dispose();
        System.exit(0);
    }

    // Binder en tast til en handling, mens panelet er i vinduet
    private void bindKey(JComponent comp, String key, Runnable action) {
        String name = "key-" + key;
        comp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(key), name);
        comp.getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }
}