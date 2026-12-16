import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;

/**
 * En kanin, der sidder nederst i højre hjørne af en side.
 *
 * Kaninen tegnes med Java2D (ingen billedfiler), så den virker uden at ændre
 * projektets opsætning. Sæt panelet i EAST på en side med BorderLayout:
 *
 *     side.add(indhold, BorderLayout.CENTER);
 *     side.add(new RabbitPanel(), BorderLayout.EAST);
 *
 * Kaninens ramme (fra ørespidser til fødder) fylder mindst MIN_SHARE af siden.
 * Vil du have en større eller mindre kanin, så ret tallet MIN_SHARE herunder.
 */
public class RabbitPanel extends JPanel {

    // Andelen af siden som kaninen mindst skal fylde (0.15 = 15 %)
    public static final double MIN_SHARE = 0.15;

    // Kaninen er 270 høj og 200 bred i sin egen tegning
    private static final double DESIGN_W = 200;
    private static final double DESIGN_H = 270;
    private static final double RATIO = DESIGN_H / DESIGN_W;   // højde / bredde = 1,35

    // Tegningen fylder ca. 97 % af sin ramme (stregerne er lidt inde fra kanten).
    // Vi regner med 96 %, så kaninen helt sikkert når MIN_SHARE.
    private static final double ART_FILL = 0.96;

    private int fixedWidth;   // 0 = følg vinduets størrelse

    /** Til sider i hovedvinduet: kaninen følger vinduets størrelse. */
    public RabbitPanel() {
        this(0);
    }

    /** Til popups og faste vinduer: kaninen har en fast bredde (se widthBeside). */
    public RabbitPanel(int fixedWidth) {
        this.fixedWidth = fixedWidth;
        setOpaque(false);
    }

    /** Ændrer den faste bredde (bruges af popups, der gør kaninen større trin for trin). */
    public void setFixedWidth(int fixedWidth) {
        this.fixedWidth = fixedWidth;
        revalidate();
    }

    /** Fylder kaninen mindst MIN_SHARE af en side på denne størrelse? */
    public boolean fillsEnough(Dimension page) {
        Dimension size = getPreferredSize();
        double rabbitArea = (double) size.width * size.height * ART_FILL;
        return rabbitArea >= MIN_SHARE * page.width * page.height;
    }

    // =====================================================
    // Størrelse
    // =====================================================

    /** Bredde så kaninen fylder mindst MIN_SHARE af en side på pageWidth x pageHeight. */
    public static int widthForPage(int pageWidth, int pageHeight) {
        double area = MIN_SHARE * pageWidth * pageHeight / ART_FILL;
        return (int) Math.ceil(Math.sqrt(area / RATIO));
    }

    /**
     * Bredde så kaninen fylder mindst MIN_SHARE af (indholdet + kaninen), når kaninen
     * står til højre for et indhold på contentWidth x contentHeight.
     */
    public static int widthBeside(int contentWidth, int contentHeight) {
        int rabbitWidth = 40;

        while (true) {
            int rabbitHeight = (int) Math.round(rabbitWidth * RATIO);
            int pageHeight = Math.max(contentHeight, rabbitHeight);

            double rabbitArea = (double) rabbitWidth * rabbitHeight * ART_FILL;
            double pageArea = (double) (contentWidth + rabbitWidth) * pageHeight;

            if (rabbitArea >= MIN_SHARE * pageArea) {
                return rabbitWidth;
            }
            rabbitWidth++;
        }
    }

    @Override
    public Dimension getPreferredSize() {
        if (fixedWidth > 0) {
            return new Dimension(fixedWidth, (int) Math.round(fixedWidth * RATIO));
        }

        // Følg vinduet: layoutet giver selv panelet hele højden
        Dimension page = pageSize();
        return new Dimension(widthForPage(page.width, page.height), 1);
    }

    private Dimension pageSize() {
        Window window = SwingUtilities.getWindowAncestor(this);

        if (window instanceof RootPaneContainer) {
            Dimension size = ((RootPaneContainer) window).getContentPane().getSize();
            if (size.width > 0 && size.height > 0) {
                return size;
            }
        }
        return new Dimension(640, 560);   // før vinduet er tegnet første gang
    }

    // =====================================================
    // Tegning
    // =====================================================

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Skalér tegningen, så den passer, og sæt den nederst i højre hjørne
        double scale = Math.min(getWidth() / DESIGN_W, getHeight() / DESIGN_H);
        double x = getWidth() - DESIGN_W * scale;
        double y = getHeight() - DESIGN_H * scale;

        g2.translate(x, y);
        g2.scale(scale, scale);
        drawRabbit(g2);

        g2.dispose();
    }

    // Tegnet på et lærred på 200 x 270
    private void drawRabbit(Graphics2D g) {
        Color fur = new Color(246, 246, 248);
        Color outline = new Color(85, 85, 95);
        Color pink = new Color(255, 182, 193);
        Color dark = new Color(40, 40, 50);

        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Ører (bagerst, så hovedet dækker deres nederste del)
        drawEar(g, 76, 58, -8, fur, pink, outline);
        drawEar(g, 124, 58, 8, fur, pink, outline);

        // Krop, fødder og forpoter
        fillAndOutline(g, new Ellipse2D.Double(4, 150, 192, 116), fur, outline);
        fillAndOutline(g, new Ellipse2D.Double(30, 248, 62, 20), fur, outline);
        fillAndOutline(g, new Ellipse2D.Double(108, 248, 62, 20), fur, outline);
        fillAndOutline(g, new Ellipse2D.Double(68, 214, 26, 36), fur, outline);
        fillAndOutline(g, new Ellipse2D.Double(106, 214, 26, 36), fur, outline);

        // Hoved
        fillAndOutline(g, new Ellipse2D.Double(42, 88, 116, 100), fur, outline);

        // Kinder
        g.setColor(new Color(255, 160, 175, 120));
        g.fill(new Ellipse2D.Double(56, 150, 24, 15));
        g.fill(new Ellipse2D.Double(120, 150, 24, 15));

        // Øjne
        g.setColor(dark);
        g.fill(new Ellipse2D.Double(74, 126, 12, 17));
        g.fill(new Ellipse2D.Double(114, 126, 12, 17));
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(78, 129, 4, 4));
        g.fill(new Ellipse2D.Double(118, 129, 4, 4));

        // Næse og mund
        g.setColor(pink);
        g.fill(new Ellipse2D.Double(93, 148, 14, 10));
        g.setColor(outline);
        g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Ellipse2D.Double(93, 148, 14, 10));
        g.draw(new Line2D.Double(100, 158, 100, 163));
        g.draw(new Arc2D.Double(88, 158, 12, 10, 180, 180, Arc2D.OPEN));
        g.draw(new Arc2D.Double(100, 158, 12, 10, 180, 180, Arc2D.OPEN));

        // Knurhår
        g.draw(new Line2D.Double(60, 152, 12, 142));
        g.draw(new Line2D.Double(60, 158, 12, 160));
        g.draw(new Line2D.Double(140, 152, 188, 142));
        g.draw(new Line2D.Double(140, 158, 188, 160));
    }

    private void drawEar(Graphics2D g, double centerX, double centerY, double degrees,
                         Color fur, Color pink, Color outline) {
        AffineTransform before = g.getTransform();
        g.rotate(Math.toRadians(degrees), centerX, centerY);

        fillAndOutline(g, new Ellipse2D.Double(centerX - 22, centerY - 56, 44, 112), fur, outline);

        g.setColor(pink);
        g.fill(new Ellipse2D.Double(centerX - 11, centerY - 44, 22, 84));

        g.setTransform(before);
    }

    private void fillAndOutline(Graphics2D g, Shape shape, Color fill, Color outline) {
        g.setColor(fill);
        g.fill(shape);
        g.setColor(outline);
        g.draw(shape);
    }
}
