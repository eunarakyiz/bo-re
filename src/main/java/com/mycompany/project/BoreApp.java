package com.mycompany.project;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 * BO-RE, as a single window. Replaces the separate mainpage.java, Login.java,
 * Signup.java and Borrow.java JFrames — this is now the one and only window;
 * screens are swapped in-place with a CardLayout instead of opening new
 * windows.
 * <p>
 * The frame is undecorated (no OS titlebar) so it can have rounded corners
 * like the mock-up; that means we supply our own drag-to-move and close (X)
 * button, both wired up in {@link NavBar}.
 * <p>
 * This is now the class with {@code main()} — run this to launch the app.
 */
public class BoreApp extends JFrame {

    private static final Logger logger = Logger.getLogger(BoreApp.class.getName());
    private static final int CORNER_ARC = 28;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final NavBar navBar;
    private final BorrowPanel borrowPanel;
    private final DashboardPanel dashboardPanel;
    private final AdminDashboardPanel adminDashboardPanel;
    private final LoginPanel loginPanel;
    private final SignupPanel signupPanel;
    private final ForgotPasswordPanel forgotPasswordPanel;
    private final java.awt.Rectangle screenBounds;
    private java.awt.Rectangle restoredBounds;

    public BoreApp() {
        javax.swing.RepaintManager.setCurrentManager(new TranslucentSafeRepaintManager());

        // Signup only creates Students now — make sure the one Teacher/Admin
        // account exists so there's always a way to log in as admin.
        UserHandler.ensureDefaultAdmin();

        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        setTitle("BO - RE");

        java.awt.Rectangle bounds =
                java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        screenBounds = bounds;
        setBounds(screenBounds);

        setMinimumSize(new Dimension(760, 480));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        BackgroundPanel background = new BackgroundPanel();
        background.setLayout(new java.awt.BorderLayout());
        setContentPane(background);

        // Undecorated frames need their rounded-corner shape reapplied whenever they resize.
        // Corners are only rounded when the window isn't filling the whole screen — rounding
        // right at the screen edge would just look like clipped triangles of bare desktop.
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                applyRoundedShape(background);
            }
        });
        applyRoundedShape(background);

        navBar = new NavBar(this);
        background.add(navBar, java.awt.BorderLayout.NORTH);

        cards.setOpaque(false);
        borrowPanel = new BorrowPanel();
        dashboardPanel = new DashboardPanel(this);
        adminDashboardPanel = new AdminDashboardPanel(this);
        loginPanel = new LoginPanel(this);
        signupPanel = new SignupPanel(this);
        forgotPasswordPanel = new ForgotPasswordPanel(this);
        cards.add(new HomePanel(this), "HOME");
        cards.add(loginPanel, "LOGIN");
        cards.add(signupPanel, "SIGNUP");
        cards.add(forgotPasswordPanel, "FORGOT_PASSWORD");
        cards.add(borrowPanel, "BORROW");
        cards.add(dashboardPanel, "DASHBOARD");
        cards.add(adminDashboardPanel, "ADMIN_DASHBOARD");
        background.add(cards, java.awt.BorderLayout.CENTER);

        showHome();
    }

    // ---------- Navigation ----------

    private void applyRoundedShape(BackgroundPanel background) {
        boolean fullScreen = getWidth() >= screenBounds.width && getHeight() >= screenBounds.height;
        int arc = fullScreen ? 0 : CORNER_ARC;
        setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), arc, arc));
        background.setCornerArc(arc);
    }

    /** True while the window is filling the whole screen (vs. a smaller "restored" size). */
    public boolean isFullScreen() {
        return getWidth() >= screenBounds.width && getHeight() >= screenBounds.height;
    }

    public void minimizeWindow() {
        setExtendedState(java.awt.Frame.ICONIFIED);
    }

    /** Toggles between full-screen and a smaller centered "restored" window size. */
    public void toggleMaximize() {
        if (isFullScreen()) {
            if (restoredBounds == null) {
                int w = 1000, h = 620;
                restoredBounds = new java.awt.Rectangle(
                        screenBounds.x + (screenBounds.width - w) / 2,
                        screenBounds.y + (screenBounds.height - h) / 2,
                        w, h);
            }
            setBounds(restoredBounds);
        } else {
            restoredBounds = getBounds();
            setBounds(screenBounds);
        }
    }

    /**
     * Makes the given button the window's "default" button, so pressing
     * Enter anywhere on the currently-shown screen (including while typing
     * in a text field) triggers it — same as clicking it. Pass null to
     * clear it (e.g. for screens with no obvious primary action).
     */
    public void setDefaultButton(javax.swing.JButton button) {
        getRootPane().setDefaultButton(button);
    }

    public void showHome() {
        cardLayout.show(cards, "HOME");
        navBar.setActive("HOME");
        setDefaultButton(null);
    }

    public void showLogin() {
        cardLayout.show(cards, "LOGIN");
        navBar.setActive("LOGIN");
        setDefaultButton(loginPanel.getLoginButton());
    }

    public void showSignup() {
        cardLayout.show(cards, "SIGNUP");
        navBar.setActive("SIGNUP");
        setDefaultButton(signupPanel.getSignupButton());
    }

    public void showForgotPassword() {
        cardLayout.show(cards, "FORGOT_PASSWORD");
        navBar.setActive("LOGIN");
        setDefaultButton(forgotPasswordPanel.getSubmitButton());
    }

    public void showBorrow() {
        borrowPanel.refreshFlow(this);
        cardLayout.show(cards, "BORROW");
        navBar.setActive("BORROW");
        setDefaultButton(null);
    }

    public void showDashboard() {
        dashboardPanel.refresh();
        cardLayout.show(cards, "DASHBOARD");
        navBar.setActive("DASHBOARD");
    }

    public void showAdminDashboard() {
        adminDashboardPanel.refresh();
        cardLayout.show(cards, "ADMIN_DASHBOARD");
        navBar.setActive("ADMIN_DASHBOARD");
    }

    /** Routes to the right dashboard for whoever is currently logged in. */
    public void showDashboardForRole() {
        if ("TEACHER_ADMIN".equals(Session.getRole())) {
            showAdminDashboard();
        } else {
            showDashboard();
        }
    }

    public void showAbout() {
        new AboutDialog(this).setVisible(true);
    }

    public void showTutorial() {
        new TutorialDialog(this).setVisible(true);
    }

    // RETURN goes straight to the dashboard's Borrowed Items tab (or the admin's
    // All Borrow Records tab), which is where returning something actually happens now.
    public void onReturn() {
        if (!Session.requireLogin(this)) {
            return;
        }
        if ("TEACHER_ADMIN".equals(Session.getRole())) {
            showAdminDashboard();
        } else {
            showDashboard();
        }
    }

    public void onBorrow() {
        if (!Session.requireLogin(this)) {
            return;
        }
        showBorrow();
    }

    public static void main(String args[]) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ex) {
            logger.log(Level.SEVERE, null, ex);
        }

        EventQueue.invokeLater(() -> new BoreApp().setVisible(true));
    }
}