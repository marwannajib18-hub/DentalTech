package ma.project.dentalTech.mvc.ui.frames;

import ma.project.dentalTech.mvc.controllers.authentificationModule.api.LoginController;
import ma.project.dentalTech.mvc.ui.palette.utils.ImageTools;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.Map;

public class LoginUI extends JFrame {

    private final LoginController controller;

    private JTextField txt_lg;
    private JPasswordField txt_pass;

    private JLabel lbl_err_login, lbl_err_pass, lbl_err_global;
    private JButton btLogin;

    // Custom Colors
    private static final Color GLASS_BG = new Color(20, 30, 50, 200); // Dark Blue Transparent
    private static final Color TEXT_COLOR = new Color(240, 240, 255);
    private static final Color ACCENT_COLOR = new Color(0, 230, 255); // Cyan Neon

    public LoginUI(LoginController controller) {
        this.controller = controller;

        setTitle("Cabinet Dentaire - Connexion");
        setSize(900, 600); // Matches typical wallpaper aspect better
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(true);

        // Icone Application
        try {
            setIconImage(new ImageIcon(getClass().getResource("/static/icons/logo.png")).getImage());
        } catch (Exception ignored) {
        }

        // Construction UI
        setContentPane(buildRoot());

        // Round corners
        try {
            setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));
        } catch (Exception ignored) {
        }

        installKeyBindings();
        installDragSupport();
    }

    // Actions
    private void loginAction(ActionEvent e) {
        clearErrors();
        String login = txt_lg.getText();
        String pass = new String(txt_pass.getPassword());
        controller.onLoginRequested(login, pass);
    }

    // API
    public void showFieldErrors(Map<String, String> errors) {
        if (errors == null || errors.isEmpty())
            return;

        lbl_err_login.setText(errors.getOrDefault("login", " "));
        lbl_err_pass.setText(errors.getOrDefault("password", " "));
        lbl_err_global.setText(errors.getOrDefault("_global", " "));

        Color errorColor = new Color(255, 80, 80);
        if (errors.containsKey("login")) {
            txt_lg.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(errorColor, 2),
                    BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        }
        if (errors.containsKey("password")) {
            txt_pass.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(errorColor, 2),
                    BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        }
    }

    public void clearErrors() {
        lbl_err_login.setText("");
        lbl_err_pass.setText("");
        lbl_err_global.setText("");

        Color borderCol = new Color(100, 150, 200, 100);
        txt_lg.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderCol, 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        txt_pass.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderCol, 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)));
    }

    // UI Builders
    private JPanel buildRoot() {
        // Use BackgroundPanel as root
        ma.project.dentalTech.mvc.ui.palette.utils.BackgroundPanel root = new ma.project.dentalTech.mvc.ui.palette.utils.BackgroundPanel(
                "/images/background_theme.jpg");
        root.setLayout(new GridBagLayout());
        root.setBorder(BorderFactory.createLineBorder(new Color(50, 100, 200), 1)); // Subtle border

        // --- GLASS CARD ---
        JPanel glassCard = new JPanel();
        glassCard.setLayout(new BoxLayout(glassCard, BoxLayout.Y_AXIS));
        glassCard.setBackground(GLASS_BG);
        glassCard.setOpaque(true); // semi-transparent via color alpha
        glassCard.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        glassCard.setPreferredSize(new Dimension(400, 500));

        // Welcome
        JLabel lblTitle = new JLabel("Connexion");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        glassCard.add(lblTitle);

        glassCard.add(Box.createVerticalStrut(10));

        JLabel lblSub = new JLabel("Accédez à votre espace sécurisé");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSub.setForeground(new Color(200, 220, 255));
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);
        glassCard.add(lblSub);

        glassCard.add(Box.createVerticalStrut(40));

        // Inputs
        JLabel lblUser = new JLabel("Identifiant");
        lblUser.setForeground(ACCENT_COLOR);
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        glassCard.add(lblUser);
        glassCard.add(Box.createVerticalStrut(5));

        txt_lg = new JTextField("");
        styleField(txt_lg);
        glassCard.add(txt_lg);

        lbl_err_login = new JLabel(" "); // Error placeholder
        lbl_err_login.setForeground(Color.RED);
        glassCard.add(lbl_err_login);

        glassCard.add(Box.createVerticalStrut(15));

        JLabel lblPass = new JLabel("Mot de passe");
        lblPass.setForeground(ACCENT_COLOR);
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        glassCard.add(lblPass);
        glassCard.add(Box.createVerticalStrut(5));

        txt_pass = new JPasswordField(""); // Corrected password hint ? No, keep generic or last used
        styleField(txt_pass);
        glassCard.add(txt_pass);

        lbl_err_pass = new JLabel(" ");
        lbl_err_pass.setForeground(Color.RED);
        glassCard.add(lbl_err_pass);

        glassCard.add(Box.createVerticalStrut(30));

        // Button
        btLogin = new GradientButton("SE CONNECTER", ACCENT_COLOR, new Color(0, 150, 200));
        btLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btLogin.addActionListener(this::loginAction);
        glassCard.add(btLogin);

        lbl_err_global = new JLabel(" ");
        lbl_err_global.setAlignmentX(Component.CENTER_ALIGNMENT);
        glassCard.add(lbl_err_global);

        // Add Card to Root (Center Left ish?)
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST; // Align to left side as per image flow usually
        gbc.insets = new Insets(0, 80, 0, 0); // Padding from left
        root.add(glassCard, gbc);

        // Add Close Button (Top Right)
        addCloseButton(root);

        clearErrors();
        return root;
    }

    private void styleField(JTextField field) {
        field.setOpaque(false);
        field.setBackground(new Color(255, 255, 255, 20)); // ultra transparent white
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setPreferredSize(new Dimension(300, 40));
    }

    private void addCloseButton(JPanel root) {
        JPanel xyPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        xyPanel.setOpaque(false);
        JButton closeX = new JButton("X");
        closeX.setBorderPainted(false);
        closeX.setContentAreaFilled(false);
        closeX.setFocusPainted(false);
        closeX.setFont(new Font("Arial", Font.BOLD, 18));
        closeX.setForeground(new Color(200, 200, 200));
        closeX.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeX.addActionListener(e -> System.exit(0));
        closeX.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                closeX.setForeground(Color.WHITE);
            }

            public void mouseExited(MouseEvent e) {
                closeX.setForeground(new Color(200, 200, 200));
            }
        });
        xyPanel.add(closeX);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 0.0;
        gbc.gridwidth = 2; // Span across if needed, though we only have one column mostly
        gbc.anchor = GridBagConstraints.NORTHEAST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Root has GridBagLayout. glassCard is at gridx=0, gridy=0.
        // We want Close button at Top Right.
        // We can place it at gridx=1 (if glassCard is at 0) or overlap it?
        // GridBag allows overlapping if we reuse grid x/y.
        // But simpler: glassCard is WEST. CloseButton is NORTHEAST.
        // They can share the same cell 0,0 provided we set weights correctly.

        root.add(xyPanel, gbc);
    }

    // Helper to fix the structure in buildRoot properly
    // Re-writing buildRoot logic...

    private void installKeyBindings() {
        InputMap inputMap = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getRootPane().getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "LOGIN");
        actionMap.put("LOGIN", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loginAction(e);
            }
        });
    }

    private void installDragSupport() {
        MouseAdapter ma = new MouseAdapter() {
            int lastX, lastY;

            @Override
            public void mousePressed(MouseEvent e) {
                lastX = e.getXOnScreen();
                lastY = e.getYOnScreen();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                int x = e.getXOnScreen();
                int y = e.getYOnScreen();
                setLocation(getLocation().x + (x - lastX), getLocation().y + (y - lastY));
                lastX = x;
                lastY = y;
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    // --- Custom Components ---

    static class GradientButton extends JButton {
        private final Color c1, c2;

        public GradientButton(String text, Color c1, Color c2) {
            super(text);
            this.c1 = c1;
            this.c2 = c2;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(Color.BLACK); // Cyan bg -> Black text often readable, but WHITE is safer for modern look
            setForeground(new Color(10, 20, 40));
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint gp = new GradientPaint(0, 0, c1, getWidth(), 0, c2);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

            // Hover effect?
            if (getModel().isRollover()) {
                g2.setColor(new Color(255, 255, 255, 50));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
