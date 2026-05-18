package com.uanplayer;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Entry point for the UAN Player application.
 *
 * Flow:
 *   1. Show the welcome screen (dark theme, logo, Sign In / Exit buttons).
 *   2. On "Sign In" → open the Song & Library Manager window.
 *
 * Run from the command line:
 *   javac -d out Song.java MusicLibrary.java SongTableModel.java LibraryPanel.java MusicPlayer.java
 *   java -cp out com.uanplayer.MusicPlayer
 *
 * Or package as a JAR with Main-Class: com.uanplayer.MusicPlayer and run:
 *   java -jar UanPlayer.jar
 */
public class MusicPlayer {

    // ── Colour palette (shared across both windows) ────────────────────────
    static final Color BG        = new Color(0x0a, 0x0d, 0x12);
    static final Color BG2       = new Color(0x11, 0x16, 0x20);
    static final Color BLUE      = new Color(0x1a, 0x7f, 0xe8);
    static final Color TEXT      = new Color(0xe8, 0xea, 0xf0);
    static final Color MUTED     = new Color(0x88, 0x92, 0xa4);
    static final Color BORDER    = new Color(0x1e, 0x2d, 0x4a);

    // ─────────────────────────────────────────────────────────────────────────
    //  main
    // ─────────────────────────────────────────────────────────────────────────

    public static void main(String[] args) {
        // Use the system look-and-feel as a base so components render cleanly,
        // then override every colour ourselves.
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Disable the default focus ring decoration that leaks the system theme
        UIManager.put("Button.focus",          new Color(0, 0, 0, 0));
        UIManager.put("TextField.selectionBackground", BLUE);

        SwingUtilities.invokeLater(MusicPlayer::showWelcomeScreen);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Welcome screen
    // ─────────────────────────────────────────────────────────────────────────

    private static void showWelcomeScreen() {
        JFrame frame = new JFrame("Welcome screen");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(430, 510);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        // ── Root panel ──
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        // ── Top title ──
        JLabel welcomeLabel = new JLabel("Welcome to the world of music", SwingConstants.CENTER);
        welcomeLabel.setForeground(TEXT);
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        welcomeLabel.setBorder(new EmptyBorder(28, 20, 0, 20));
        root.add(welcomeLabel, BorderLayout.NORTH);

        // ── Centre: logo + tag line ──
        JPanel centre = new JPanel();
        centre.setBackground(BG);
        centre.setLayout(new BoxLayout(centre, BoxLayout.Y_AXIS));
        centre.setBorder(new EmptyBorder(30, 40, 20, 40));

        LogoLabel logo = new LogoLabel(100, 100);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        centre.add(logo);

        centre.add(Box.createVerticalStrut(22));

        JLabel tagLine = new JLabel("UAN PLAYER", SwingConstants.CENTER);
        tagLine.setForeground(TEXT);
        tagLine.setFont(new Font("SansSerif", Font.BOLD, 30));
        tagLine.setAlignmentX(Component.CENTER_ALIGNMENT);
        centre.add(tagLine);

        root.add(centre, BorderLayout.CENTER);

        // ── Bottom buttons ──
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(BG);
        btnPanel.setLayout(new BoxLayout(btnPanel, BoxLayout.Y_AXIS));
        btnPanel.setBorder(new EmptyBorder(0, 60, 50, 60));

        // "Sign in" — lighter outline style
        JButton signIn = createPillButton("Sign in", TEXT, new Color(0x22, 0x2d, 0x42));
        signIn.addActionListener(e -> {
            frame.dispose();
            showLibraryWindow();
        });
        btnPanel.add(signIn);
        btnPanel.add(Box.createVerticalStrut(14));

        // "Exit" — blue filled style
        JButton exit = createPillButton("Exit", TEXT, BLUE);
        exit.addActionListener(e -> System.exit(0));
        btnPanel.add(exit);

        root.add(btnPanel, BorderLayout.SOUTH);

        frame.setContentPane(root);
        frame.setVisible(true);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Library manager window
    // ─────────────────────────────────────────────────────────────────────────

    private static void showLibraryWindow() {
        MusicLibrary library = buildDefaultLibrary();

        JFrame frame = new JFrame("Song & Library GUI");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(820, 560);
        frame.setMinimumSize(new Dimension(700, 460));
        frame.setLocationRelativeTo(null);

        // ── Header bar ──
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(BG2);
        header.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(8, 14, 8, 14)));

        LogoLabel headerLogo = new LogoLabel(44, 44);
        header.add(headerLogo, BorderLayout.WEST);

        JPanel titleBlock = new JPanel(new GridLayout(2, 1));
        titleBlock.setBackground(BG2);
        JLabel appTitle = new JLabel("Music Library Manager");
        appTitle.setForeground(TEXT);
        appTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        JLabel appSub = new JLabel("UAN PLAYER  ·  MUSIC SOUND");
        appSub.setForeground(MUTED);
        appSub.setFont(new Font("SansSerif", Font.PLAIN, 10));
        titleBlock.add(appTitle);
        titleBlock.add(appSub);
        header.add(titleBlock, BorderLayout.CENTER);

        frame.add(header,             BorderLayout.NORTH);
        frame.add(new LibraryPanel(library), BorderLayout.CENTER);
        frame.setVisible(true);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Default library data (same songs shown in the screenshot)
    // ─────────────────────────────────────────────────────────────────────────

    private static MusicLibrary buildDefaultLibrary() {
        MusicLibrary lib = new MusicLibrary();
        lib.addSong(new Song("Bohemian Rhapsody",  "Queen",           "A Night at the Opera", "5:55"));
        lib.addSong(new Song("Imagine",            "John Lennon",     "Imagine",              "3:03"));
        lib.addSong(new Song("Love Story",         "John Lennon",     "A Night at the Opera", "3:35"));
        lib.addSong(new Song("Acoustic Escape",    "Tam Desenneand",  "Precusion",            "5:39"));
        lib.addSong(new Song("Shape of You",       "Badi habits",     "Shape of You",         "4:03"));
        lib.addSong(new Song("The First Physist",  "Tore Shawen",     "A Night at the Opera", "4:42"));
        lib.addSong(new Song("Free Mind",          "John Lennon",     "Imagine",              "3:03"));
        return lib;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Shared widget builders
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * A pill-shaped (fully rounded) button used on the welcome screen.
     *
     * @param text    button label
     * @param fg      foreground / text colour
     * @param bgColor normal background colour (hovered version is slightly brighter)
     */
    private static JButton createPillButton(String text, Color fg, Color bgColor) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getModel().isRollover() ? bgColor.brighter() : bgColor;
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
                super.paintComponent(g);
            }
        };
        btn.setForeground(fg);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Inner class: hand-drawn logo component
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * A lightweight JComponent that draws the UAN Player music-note logo
     * entirely with Java2D — no external image file required.
     *
     * The logo adapts to any size set via the constructor.
     */
    static class LogoLabel extends JComponent {

        private final int w;
        private final int h;

        LogoLabel(int width, int height) {
            this.w = width;
            this.h = height;
            setPreferredSize(new Dimension(width, height));
            setMinimumSize(new Dimension(width, height));
            setMaximumSize(new Dimension(width, height));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int cx = w / 2;
            int cy = h / 2;
            int r  = Math.min(w, h) / 2 - 2;

            // Dark circle background
            g2.setColor(new Color(0x0e, 0x19, 0x29));
            g2.fillOval(cx - r, cy - r, r * 2, r * 2);

            // Three horizontal equaliser bars
            g2.setColor(BLUE);
            g2.setStroke(new BasicStroke(Math.max(2f, r * 0.09f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int[] barWidths = { r, (int)(r * 0.72), (int)(r * 0.88) };
            int   spacing   = (int)(r * 0.30);
            for (int i = 0; i < 3; i++) {
                int y  = cy - spacing + i * spacing;
                int x0 = cx - barWidths[i] / 2;
                int x1 = cx + barWidths[i] / 2 - (int)(r * 0.28);
                g2.drawLine(x0, y, x1, y);
            }

            // Music-note filled circle (top-right of the bars)
            int noteR = (int)(r * 0.22);
            g2.fillOval(cx + (int)(r * 0.22), cy - spacing - noteR / 2, noteR * 2, noteR * 2);

            // "MUSIC SOUND" sub-text at the bottom
            int fontSize = Math.max(6, r / 5);
            g2.setFont(new Font("SansSerif", Font.PLAIN, fontSize));
            g2.setColor(MUTED);
            FontMetrics fm  = g2.getFontMetrics();
            String      sub = "MUSIC SOUND";
            g2.drawString(sub, cx - fm.stringWidth(sub) / 2, cy + r - 2);
        }
    }
}
