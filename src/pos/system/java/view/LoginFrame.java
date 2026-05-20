package pos.system.java.view;

import pos.system.java.dao.UserDAO;
import pos.system.java.model.User;
import pos.system.java.util.ImageUtil;
import pos.system.java.util.Session;
import pos.system.java.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.Optional;

/**
 * Pantalla de inicio de sesión.
 * Diseño moderno: lado izquierdo branding con gradiente, lado derecho formulario.
 */
public class LoginFrame extends JFrame {

    private JTextField     txtUser;
    private JPasswordField txtPass;
    private JCheckBox      chkShow;
    private JLabel         lblError;
    private JButton        btnLogin;

    public LoginFrame() {
        setTitle("Bar POS — Iniciar Sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(880, 560);
        setMinimumSize(new Dimension(760, 500));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(buildHero(),  BorderLayout.WEST);
        add(buildForm(),  BorderLayout.CENTER);
        getRootPane().setDefaultButton(btnLogin);
        SwingUtilities.invokeLater(() -> txtUser.requestFocusInWindow());
    }

    // ── Hero izquierdo (branding con gradiente) ───────────────────────────────

    private JPanel buildHero() {
        JPanel hero = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                        0, 0, UITheme.SIDEBAR_BG,
                        0, getHeight(), UITheme.PRIMARY_H);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // acento amarillo abajo
                g2.setColor(UITheme.WARNING);
                g2.fillRect(0, getHeight() - 4, getWidth(), 4);
                // círculos decorativos
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillOval(-80, -80, 220, 220);
                g2.fillOval(getWidth() - 140, getHeight() - 200, 280, 280);
                g2.dispose();
            }
        };
        hero.setPreferredSize(new Dimension(380, 0));
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setBorder(new EmptyBorder(60, 40, 40, 40));

        JLabel logo = new JLabel("🍺");
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Bar POS Manager");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Sistema de Punto de Venta");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(new Color(203, 213, 225));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        hero.add(logo);
        hero.add(Box.createVerticalStrut(20));
        hero.add(title);
        hero.add(Box.createVerticalStrut(6));
        hero.add(sub);
        hero.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("UTS — Grupo E194 · POO 2026");
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setForeground(new Color(148, 163, 184));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        hero.add(footer);
        return hero;
    }

    // ── Formulario derecho ────────────────────────────────────────────────────

    private JPanel buildForm() {
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(UITheme.PAGE_BG);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1),
                new EmptyBorder(36, 40, 32, 40)));
        card.setPreferredSize(new Dimension(380, 420));

        JLabel hi = new JLabel("Bienvenido");
        hi.setFont(UITheme.h1());
        hi.setForeground(UITheme.TXT_H);
        hi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hint = new JLabel("Ingresa tus credenciales para continuar");
        hint.setFont(UITheme.body());
        hint.setForeground(UITheme.TXT_MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Usuario
        JLabel lblUser = fieldLabel("Usuario");
        txtUser = UITheme.textField();
        txtUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Password
        JLabel lblPass = fieldLabel("Contraseña");
        txtPass = new JPasswordField();
        txtPass.setFont(UITheme.body());
        txtPass.setForeground(UITheme.TXT_BODY);
        txtPass.setBackground(UITheme.CARD_BG);
        txtPass.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1),
                new EmptyBorder(7, 12, 7, 12)));
        txtPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        chkShow = new JCheckBox("Mostrar contraseña");
        chkShow.setOpaque(false);
        chkShow.setFont(UITheme.small());
        chkShow.setForeground(UITheme.TXT_MUTED);
        chkShow.setAlignmentX(Component.LEFT_ALIGNMENT);
        chkShow.addActionListener(e -> txtPass.setEchoChar(chkShow.isSelected() ? (char)0 : '•'));

        // Error
        lblError = new JLabel(" ");
        lblError.setFont(UITheme.small());
        lblError.setForeground(UITheme.DANGER);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Botón login
        btnLogin = UITheme.btnPrimary("Iniciar sesión", ImageUtil.getIcon("ic_person.png", 16, 16));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogin.addActionListener(e -> doLogin());

        // Hint credenciales por defecto
        JLabel defaults = new JLabel("<html><span style='color:#64748b;'>Por defecto: </span>"
                + "<b style='color:#1e40af;'>admin</b> / <b style='color:#1e40af;'>admin123</b></html>");
        defaults.setFont(UITheme.small());
        defaults.setAlignmentX(Component.LEFT_ALIGNMENT);
        defaults.setBorder(new EmptyBorder(8, 0, 0, 0));

        card.add(hi);
        card.add(Box.createVerticalStrut(4));
        card.add(hint);
        card.add(Box.createVerticalStrut(22));
        card.add(lblUser);
        card.add(Box.createVerticalStrut(6));
        card.add(txtUser);
        card.add(Box.createVerticalStrut(14));
        card.add(lblPass);
        card.add(Box.createVerticalStrut(6));
        card.add(txtPass);
        card.add(Box.createVerticalStrut(8));
        card.add(chkShow);
        card.add(Box.createVerticalStrut(8));
        card.add(lblError);
        card.add(Box.createVerticalStrut(8));
        card.add(btnLogin);
        card.add(defaults);

        // Enter en cualquier campo dispara login
        ActionListener submit = e -> doLogin();
        txtUser.addActionListener(submit);
        txtPass.addActionListener(submit);

        right.add(card);
        return right;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.bold());
        l.setForeground(UITheme.TXT_H);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    // ── Acción de login ───────────────────────────────────────────────────────

    private void doLogin() {
        String user = txtUser.getText().trim();
        char[] pwd  = txtPass.getPassword();
        if (user.isEmpty() || pwd.length == 0) {
            showError("Ingresa usuario y contraseña.");
            return;
        }
        btnLogin.setEnabled(false);
        lblError.setText(" ");
        // Sin hilo aparte: hash es rápido (~10k iter). Mantener UI simple.
        try {
            Optional<User> u = UserDAO.authenticate(user, pwd);
            if (u.isPresent()) {
                Session.setCurrentUser(u.get());
                java.util.Arrays.fill(pwd, '\0');
                dispose();
                SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
            } else {
                showError("Usuario o contraseña incorrectos.");
                txtPass.setText("");
                txtPass.requestFocusInWindow();
            }
        } catch (Exception ex) {
            showError("Error al iniciar sesión: " + ex.getMessage());
        } finally {
            btnLogin.setEnabled(true);
        }
    }

    private void showError(String msg) {
        lblError.setText(msg);
    }
}
