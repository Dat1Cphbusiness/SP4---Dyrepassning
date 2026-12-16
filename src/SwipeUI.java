import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.InvocationTargetException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

/**
 * Tinder-agtigt vindue til at vælge dyrepasser.
 *
 *   X  (eller pil venstre)  = swipe til venstre  = nej tak
 *   Y  (eller pil højre)    = swipe til højre    = ja tak -> bookingen oprettes
 *   ESC                     = luk vinduet
 *
 * Efter første "ja" er bookingen oprettet, og swipingen stopper (så de samme
 * kæledyr ikke kan dobbeltbookes hos flere passere).
 */
public class SwipeUI {

    private static final int CARD_W = 340;
    private static final int CARD_H = 380;
    private static final int STEP = 45;          // pixels pr. animations-step

    private final ArrayList<User> sitters;
    private final User owner;
    private final ArrayList<Pet> pets;
    private final LocalDate from;
    private final LocalDate to;
    private final BookingLogic bookingLogic;

    private int index = 0;                       // hvilken passer vi kigger på
    private int offsetX = 0;                     // kortets vandrette position
    private int direction = 0;                   // -1 = nej, 1 = ja
    private boolean animating = false;
    private Booking booking = null;              // sat hvis brugeren swiper ja
    private String status = "";

    private JDialog dialog;
    private CardPanel cardPanel;
    private Timer timer;

    public SwipeUI(ArrayList<User> sitters, User owner, ArrayList<Pet> pets,
                   LocalDate from, LocalDate to, BookingLogic bookingLogic) {
        this.sitters = sitters;
        this.owner = owner;
        this.pets = pets;
        this.from = from;
        this.to = to;
        this.bookingLogic = bookingLogic;
    }

    /** Åbner vinduet og venter, til det lukkes. Returnerer bookingen, eller null. */
    public Booking show() {
        if (sitters.isEmpty()) {
            return null;
        }

        // Fra GUI'en kaldes vi allerede på Swing-tråden; fra konsollen skal vi derover
        if (SwingUtilities.isEventDispatchThread()) {
            buildAndShow();
        } else {
            try {
                SwingUtilities.invokeAndWait(this::buildAndShow);
            } catch (InvocationTargetException | InterruptedException e) {
                System.out.println("Kunne ikke åbne swipe-vinduet: " + e.getMessage());
            }
        }

        return booking;
    }

    // ---------- Opbygning af vinduet ----------

    private void buildAndShow() {
        dialog = new JDialog((Frame) null, "Swipe efter dyrepasser", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        cardPanel = new CardPanel();
        cardPanel.setPreferredSize(new Dimension(CARD_W + 100, CARD_H + 130));

        // Kaninen står til højre for kortet, nederst i hjørnet
        int rabbitWidth = RabbitPanel.widthBeside(CARD_W + 100, CARD_H + 130);
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(new Color(240, 240, 245));
        page.add(cardPanel, BorderLayout.CENTER);
        page.add(new RabbitPanel(rabbitWidth), BorderLayout.EAST);

        dialog.setContentPane(page);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(null);

        // X / Y og piletaster
        bindKey("X", () -> swipe(-1));
        bindKey("LEFT", () -> swipe(-1));
        bindKey("Y", () -> swipe(1));
        bindKey("RIGHT", () -> swipe(1));

        // Luk
        bindKey("ESCAPE", () -> dialog.dispose());
        bindKey("ENTER", () -> {
            if (isDone()) {
                dialog.dispose();
            }
        });

        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (timer != null) {
                    timer.stop();
                }
            }
        });

        dialog.setAlwaysOnTop(true);
        dialog.setVisible(true);   // blokerer her, indtil vinduet lukkes
    }

    private void bindKey(String key, Runnable action) {
        String name = "swipe-" + key;
        cardPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(key), name);
        cardPanel.getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    // ---------- Swipe-logik ----------

    private boolean isDone() {
        return booking != null || index >= sitters.size();
    }

    /** dir = -1 for nej (venstre), 1 for ja (højre). */
    private void swipe(int dir) {
        if (animating || isDone()) {
            return;
        }

        User sitter = sitters.get(index);
        int animationDirection = dir;

        if (dir == 1) {
            // Swipe til højre = ja -> opret bookingen
            Booking created = bookingLogic.createBooking(owner, sitter, pets, from, to);

            if (created == null) {
                status = "Kunne ikke booke " + sitter.getUsername() + ". Prøv næste.";
                animationDirection = -1;
            } else {
                booking = created;
                status = "";
            }
        } else {
            status = "Du sagde nej til " + sitter.getUsername() + ".";
        }

        direction = animationDirection;
        animating = true;

        timer = new Timer(15, e -> animationStep());
        timer.start();
    }

    private void animationStep() {
        offsetX += direction * STEP;

        // Kortet er fløjet helt ud af billedet
        if (Math.abs(offsetX) > cardPanel.getWidth()) {
            timer.stop();
            animating = false;
            offsetX = 0;
            direction = 0;
            index++;
        }

        cardPanel.repaint();
    }

    // ---------- Tegning ----------

    private class CardPanel extends JPanel {

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(240, 240, 245));
            g2.fillRect(0, 0, w, h);

            if (booking != null && !animating) {
                paintMatch(g2, w);
            } else if (index >= sitters.size() && !animating) {
                paintNoMore(g2, w);
            } else if (index < sitters.size()) {
                paintCard(g2, w);
            }

            paintFooter(g2, w, h);
            g2.dispose();
        }

        private void paintCard(Graphics2D g2, int w) {
            int x = (w - CARD_W) / 2;
            int y = 30;

            User sitter = sitters.get(index);
            SitterProfile profile = sitter.getSitterProfile();

            long days = ChronoUnit.DAYS.between(from, to) + 1;
            double total = profile.getPricePerDay() * days;

            Graphics2D c = (Graphics2D) g2.create();
            c.translate(offsetX, 0);
            c.rotate(Math.toRadians(offsetX / 20.0), w / 2.0, y + CARD_H);

            // kortet
            c.setColor(Color.WHITE);
            c.fillRoundRect(x, y, CARD_W, CARD_H, 30, 30);
            c.setColor(new Color(200, 200, 205));
            c.drawRoundRect(x, y, CARD_W, CARD_H, 30, 30);

            int tx = x + 25;
            int ty = y + 35;

            c.setColor(Color.GRAY);
            c.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            c.drawString("Dyrepasser " + (index + 1) + " af " + sitters.size(), tx, ty);

            ty += 40;
            c.setColor(new Color(30, 30, 30));
            c.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
            c.drawString(sitter.getUsername(), tx, ty);

            c.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
            ty += 35;
            c.drawString("Område: " + profile.getArea(), tx, ty);
            ty += 26;
            c.drawString("Pris: " + profile.getPricePerDay() + " kr. per dag", tx, ty);
            ty += 26;
            c.drawString("Passer: " + String.join(", ", profile.getSpecies()), tx, ty);

            ty += 36;
            c.setColor(new Color(80, 80, 80));
            c.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 15));
            drawWrapped(c, "\"" + profile.getDescription() + "\"", tx, ty,
                    CARD_W - 50, y + CARD_H - 120);

            // bunden af kortet: periode og samlet pris
            int by = y + CARD_H - 70;
            c.setColor(new Color(30, 30, 30));
            c.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
            c.drawString("Periode: " + from + " til " + to + " (" + days + " dage)", tx, by);
            c.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
            c.drawString("Samlet pris: " + total + " kr.", tx, by + 28);

            // farve-overlay og stempel mens kortet swipes
            if (offsetX != 0) {
                int alpha = Math.min(150, Math.abs(offsetX) / 2);
                boolean yes = offsetX > 0;

                c.setColor(yes ? new Color(40, 180, 80, alpha) : new Color(220, 50, 50, alpha));
                c.fillRoundRect(x, y, CARD_W, CARD_H, 30, 30);

                c.setColor(Color.WHITE);
                c.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 64));
                String stamp = yes ? "JA" : "NEJ";
                int sw = c.getFontMetrics().stringWidth(stamp);
                c.drawString(stamp, x + (CARD_W - sw) / 2, y + CARD_H / 2 + 20);
            }

            c.dispose();
        }

        private void paintMatch(Graphics2D g2, int w) {
            int x = (w - CARD_W) / 2;
            int y = 30;

            g2.setColor(Color.WHITE);
            g2.fillRoundRect(x, y, CARD_W, CARD_H, 30, 30);
            g2.setColor(new Color(40, 180, 80));
            g2.drawRoundRect(x, y, CARD_W, CARD_H, 30, 30);

            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 44));
            String title = "MATCH!";
            int tw = g2.getFontMetrics().stringWidth(title);
            g2.drawString(title, x + (CARD_W - tw) / 2, y + 70);

            g2.setColor(new Color(30, 30, 30));
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));

            int ty = y + 115;
            for (String line : booking.toString().split("\n")) {
                ty = drawWrapped(g2, line, x + 25, ty, CARD_W - 50, y + CARD_H - 60);
            }

            g2.setColor(Color.GRAY);
            g2.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 13));
            g2.drawString("Bookingen er bekræftet automatisk.", x + 25, y + CARD_H - 25);
        }

        private void paintNoMore(Graphics2D g2, int w) {
            g2.setColor(new Color(60, 60, 60));
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
            String msg = "Ikke flere dyrepassere";
            int mw = g2.getFontMetrics().stringWidth(msg);
            g2.drawString(msg, (w - mw) / 2, 30 + CARD_H / 2);
        }

        private void paintFooter(Graphics2D g2, int w, int h) {
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
            g2.setColor(Color.DARK_GRAY);

            if (!status.isEmpty()) {
                int sw = g2.getFontMetrics().stringWidth(status);
                g2.drawString(status, (w - sw) / 2, h - 75);
            }

            if (isDone() && !animating) {
                String msg = "Tryk ESC eller Enter for at lukke";
                int mw = g2.getFontMetrics().stringWidth(msg);
                g2.drawString(msg, (w - mw) / 2, h - 35);
                return;
            }

            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
            g2.setColor(new Color(220, 50, 50));
            g2.drawString("X = Nej", 40, h - 35);

            g2.setColor(new Color(40, 180, 80));
            String yes = "Y = Ja (book)";
            int yw = g2.getFontMetrics().stringWidth(yes);
            g2.drawString(yes, w - 40 - yw, h - 35);
        }

        /** Tegner tekst med linjeskift. Returnerer næste y-position. */
        private int drawWrapped(Graphics2D g, String text, int x, int y, int maxWidth, int maxY) {
            FontMetrics fm = g.getFontMetrics();
            StringBuilder line = new StringBuilder();

            for (String word : text.split(" ")) {
                String test = line.length() == 0 ? word : line + " " + word;

                if (fm.stringWidth(test) > maxWidth && line.length() > 0) {
                    if (y > maxY) {
                        return y;
                    }
                    g.drawString(line.toString(), x, y);
                    y += fm.getHeight();
                    line = new StringBuilder(word);
                } else {
                    line = new StringBuilder(test);
                }
            }

            if (line.length() > 0 && y <= maxY) {
                g.drawString(line.toString(), x, y);
                y += fm.getHeight();
            }

            return y;
        }
    }
}