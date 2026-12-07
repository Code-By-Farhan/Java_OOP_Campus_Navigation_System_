import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class GuiMain extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;
        private final Color cream = new Color(250, 246, 235);
    private final Color brown = new Color(73, 48, 32);
    private final Color gold = new Color(190, 139, 48);
    private final Color lightBrown = new Color(140, 118, 94);

     private final Navigator navigator;
  private final CardLayout cardLayout = new CardLayout();
    private final JPanel pages = new JPanel(cardLayout);

    private JTextField loginEmail, regName, regEmail, regQuestion, regAnswer;
    private JTextField forgotEmail, forgotOtp;
    private JPasswordField loginPassword, regPassword, regConfirm, forgotPassword, forgotConfirm;
    private JLabel forgotOtpLabel, forgotPasswordLabel, forgotConfirmLabel;
    private JButton forgotResetButton;
    private JComboBox<String> startBox, endBox;
    private JTextField addName, addDistance, addMinutes, addTransport;
    private JTextArea routeResult, locationResult;

    public GuiMain(Navigator navigator) {
        this.navigator = navigator;
        setTitle("USTC City Navigator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 700);
        setMinimumSize(new Dimension(820, 600));
        setLocationRelativeTo(null);
        pages.add(loginPage(), "login");
        pages.add(registerPage(), "register");
        pages.add(forgotPage(), "forgot");
        pages.add(dashboardPage(), "dashboard");
        pages.add(routePage(), "route");
        pages.add(locationsPage(), "locations");
        pages.add(addPage(), "add");
        setContentPane(pages);
        showPage("login");
    }

    private void showPage(String name) {
        cardLayout.show(pages, name);
        pages.revalidate();
        pages.repaint();
    }

    private JPanel page(String title, String subtitle) {
        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBackground(cream);
        root.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(title);
        name.setFont(new Font("Segoe UI", Font.BOLD, 27));
        name.setForeground(brown);
        name.setAlignmentX(CENTER_ALIGNMENT);
        JLabel note = new JLabel(subtitle);
        note.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        note.setForeground(lightBrown);
        note.setAlignmentX(CENTER_ALIGNMENT);
        heading.add(name);
        heading.add(Box.createVerticalStrut(5));
        heading.add(note);
        root.add(heading, BorderLayout.NORTH);
        return root;
    }

    private JPanel cardPanel() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(231, 218, 194)),
            BorderFactory.createEmptyBorder(24, 30, 24, 30)));
        card.setPreferredSize(new Dimension(430, 440));
        return card;
    }

    private JLabel addField(JPanel panel, GridBagConstraints g, String label, java.awt.Component field) {
        g.gridx = 0; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        JLabel text = new JLabel(label);
        text.setForeground(brown);
        text.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(text, g);
        g.gridy++;
        field.setPreferredSize(new Dimension(320, 34));
        panel.add(field, g);
        g.gridy++;
        return text;
    }

    private JButton button(String text, String command, boolean primary) {
        JButton button = new JButton(text);
        button.setActionCommand(command);
        button.addActionListener(this);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(primary ? Color.WHITE : brown);
        button.setBackground(primary ? gold : new Color(246, 239, 225));
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(primary ? gold : new Color(218, 202, 174), 1),
            BorderFactory.createEmptyBorder(9, 17, 9, 17)));
        return button;
    }

    private void addButtons(JPanel panel, GridBagConstraints g, JButton... buttons) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 7, 4));
        row.setOpaque(false);
        for (JButton button : buttons) row.add(button);
        g.gridx = 0; g.gridwidth = 1; g.gridy++;
        panel.add(row, g);
    }

    private JPanel loginPage() {
        JPanel root = page("USTC CITY NAVIGATOR", "Plan your journey to and from USTC");
        JPanel card = cardPanel();
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.insets = new Insets(6, 4, 6, 4);
        JLabel title = new JLabel("Welcome Back", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 21)); title.setForeground(brown);
        card.add(title, g); g.gridy++;
        loginEmail = new JTextField(); addField(card, g, "Email address", loginEmail);
        loginPassword = new JPasswordField(); addField(card, g, "Password", loginPassword);
        addButtons(card, g, button("Login", "login", true));
        addButtons(card, g, button("Create account", "goRegister", false), button("Forgot password?", "goForgot", false));
        JPanel center = new JPanel(new GridBagLayout()); center.setOpaque(false); center.add(card);
        root.add(center, BorderLayout.CENTER);
        return root;
    }

    private JPanel registerPage() {
        JPanel root = page("Create Account", "Register once to save your own account");
        JPanel card = cardPanel(); card.setPreferredSize(new Dimension(460, 570));
        GridBagConstraints g = new GridBagConstraints(); g.gridx = 0; g.gridy = 0; g.insets = new Insets(3, 4, 3, 4);
        regName = new JTextField(); addField(card, g, "Username", regName);
        regEmail = new JTextField(); addField(card, g, "Email address", regEmail);
        regPassword = new JPasswordField(); addField(card, g, "Password (8+, uppercase, number, special character)", regPassword);
        regConfirm = new JPasswordField(); addField(card, g, "Confirm password", regConfirm);
        regQuestion = new JTextField(); addField(card, g, "Security question", regQuestion);
        regAnswer = new JTextField(); addField(card, g, "Security answer", regAnswer);
        addButtons(card, g, button("Register", "register", true), button("Back", "loginPage", false));
        JPanel center = new JPanel(new GridBagLayout()); center.setOpaque(false); center.add(card);
        root.add(center, BorderLayout.CENTER); return root;
    }

    private JPanel forgotPage() {
        JPanel root = page("Recover Password", "A six-digit OTP will be printed in the application terminal");
        JPanel card = cardPanel();
        card.setPreferredSize(new Dimension(460, 500));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.insets = new Insets(6, 4, 6, 4);

        forgotEmail = new JTextField();
        addField(card, g, "Registered email", forgotEmail);
        forgotOtp = new JTextField();
        forgotOtpLabel = addField(card, g, "Six-digit OTP", forgotOtp);
        forgotPassword = new JPasswordField();
        forgotPasswordLabel = addField(card, g, "New password", forgotPassword);
        forgotConfirm = new JPasswordField();
        forgotConfirmLabel = addField(card, g, "Confirm new password", forgotConfirm);

        forgotOtpLabel.setVisible(false);
        forgotOtp.setVisible(false);
        forgotPasswordLabel.setVisible(false);
        forgotPassword.setVisible(false);
        forgotConfirmLabel.setVisible(false);
        forgotConfirm.setVisible(false);

        addButtons(card, g, button("Generate OTP", "generateOTP", true));
        forgotResetButton = button("Reset password", "resetPassword", true);
        forgotResetButton.setEnabled(false);
        addButtons(card, g, forgotResetButton, button("Back", "loginPage", false));

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(card);
        root.add(center, BorderLayout.CENTER);
        return root;
    }

    private JPanel dashboardPage() {
        JPanel root = page("Welcome to USTC City Navigator", "Choose a feature to continue");
        JPanel card = cardPanel(); card.setPreferredSize(new Dimension(500, 390));
        card.setLayout(new GridBagLayout()); GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.insets = new Insets(12, 8, 12, 8); g.fill = GridBagConstraints.HORIZONTAL;
        card.add(button("Find a route", "goRoute", true), g); g.gridy++;
        card.add(button("View all locations", "goLocations", false), g); g.gridy++;
        card.add(button("Add a location", "goAdd", false), g); g.gridy++;
        card.add(button("Logout", "logout", false), g); g.gridy++;
        card.add(button("Exit", "exit", false), g);
        JPanel center = new JPanel(new GridBagLayout()); center.setOpaque(false); center.add(card);
        root.add(center, BorderLayout.CENTER); return root;
    }

    private JPanel routePage() {
        JPanel root = page("Find Your Route", "Choose a starting place and destination");
        JPanel card = cardPanel(); card.setPreferredSize(new Dimension(540, 500));
        GridBagConstraints g = new GridBagConstraints(); g.gridx = 0; g.gridy = 0; g.insets = new Insets(7, 4, 7, 4);
        startBox = new JComboBox<String>(); endBox = new JComboBox<String>(); refreshChoices();
        addField(card, g, "Starting location", startBox);
        addField(card, g, "Destination", endBox);
        addButtons(card, g, button("Find route", "findRoute", true), button("Swap", "swap", false));
        g.gridy++; // Put the results box on the next row, not over the buttons.
        routeResult = new JTextArea(7, 34); routeResult.setEditable(false);
        routeResult.setText("Your route, distance, estimated time and transport will appear here.");
        routeResult.setLineWrap(true); routeResult.setWrapStyleWord(true);
        routeResult.setFont(new Font("Consolas", Font.PLAIN, 14)); routeResult.setBackground(new Color(250, 247, 240));
        card.add(new JScrollPane(routeResult), g); g.gridy++;
        addButtons(card, g, button("Back", "dashboard", false));
        JPanel center = new JPanel(new GridBagLayout()); center.setOpaque(false); center.add(card);
        root.add(center, BorderLayout.CENTER); return root;
    }

    private JPanel locationsPage() {
        JPanel root = page("Available Locations", "Distances and travel times are measured from USTC");
        locationResult = new JTextArea(15, 48); locationResult.setEditable(false);
        locationResult.setFont(new Font("Consolas", Font.PLAIN, 14));
        locationResult.setBackground(Color.WHITE);
        JPanel center = new JPanel(new BorderLayout(10, 10)); center.setOpaque(false);
        center.add(new JScrollPane(locationResult), BorderLayout.CENTER);
        JPanel row = new JPanel(); row.setOpaque(false); row.add(button("Refresh", "refreshLocations", false)); row.add(button("Back", "dashboard", true));
        center.add(row, BorderLayout.SOUTH); root.add(center, BorderLayout.CENTER);
        return root;
    }

    private JPanel addPage() {
        JPanel root = page("Add Location", "Enter this place's distance and time from USTC");
        JPanel card = cardPanel(); GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.insets = new Insets(6, 4, 6, 4);
        addName = new JTextField(); addField(card, g, "Location name", addName);
        addDistance = new JTextField(); addField(card, g, "Distance from USTC (km)", addDistance);
        addMinutes = new JTextField(); addField(card, g, "Travel time from USTC (minutes)", addMinutes);
        addTransport = new JTextField(); addField(card, g, "Transport", addTransport);
        addButtons(card, g, button("Save location", "saveLocation", true), button("Back", "dashboard", false));
        JPanel center = new JPanel(new GridBagLayout()); center.setOpaque(false); center.add(card);
        root.add(center, BorderLayout.CENTER); return root;
    }

    private void refreshChoices() {
        if (startBox == null || endBox == null) return;
        List<Location> list = navigator.getLocations();
        startBox.removeAllItems(); endBox.removeAllItems();
        for (Location location : list) { startBox.addItem(location.getName()); endBox.addItem(location.getName()); }
    }

    private void showLocations() {
        StringBuilder text = new StringBuilder("DEMONSTRATION VALUES — replace with your measured values.\n\n");
        for (Location location : navigator.getLocations()) {
            text.append(String.format("%-18s %6.2f km   %3d min   %s%n", location.getName(),
                location.getDistanceFromUstc(), location.getMinutesFromUstc(), location.getTransport()));
        }
        locationResult.setText(text.toString());
    }

    private void message(String text) { JOptionPane.showMessageDialog(this, text, "USTC City Navigator", JOptionPane.INFORMATION_MESSAGE); }

    public void actionPerformed(ActionEvent event) {
        String command = event.getActionCommand();
        try {
            if (command.equals("login")) {
                if (navigator.login(loginEmail.getText(), new String(loginPassword.getPassword()))) showPage("dashboard");
                else message("Email or password is incorrect.");
            } else if (command.equals("goRegister")) showPage("register");
            else if (command.equals("goForgot")) {
                forgotEmail.setText(""); forgotOtp.setText(""); forgotPassword.setText(""); forgotConfirm.setText("");
                forgotOtpLabel.setVisible(false); forgotOtp.setVisible(false);
                forgotPasswordLabel.setVisible(false); forgotPassword.setVisible(false);
                forgotConfirmLabel.setVisible(false); forgotConfirm.setVisible(false);
                forgotResetButton.setEnabled(false);
                showPage("forgot");
            }
            else if (command.equals("loginPage")) showPage("login");
            else if (command.equals("register")) {
                if (!new String(regPassword.getPassword()).equals(new String(regConfirm.getPassword()))) { message("Passwords do not match."); return; }
                String result = navigator.register(regName.getText(), regEmail.getText(), new String(regPassword.getPassword()), regQuestion.getText(), regAnswer.getText());
                if (result.isEmpty()) { message("Registration successful. Please log in."); showPage("login"); }
                else message(result);
            } else if (command.equals("generateOTP")) {
                String result = navigator.generateOTP(forgotEmail.getText());
                if (result.isEmpty()) {
                    forgotOtpLabel.setVisible(true);
                    forgotOtp.setVisible(true);
                    forgotPasswordLabel.setVisible(true);
                    forgotPassword.setVisible(true);
                    forgotConfirmLabel.setVisible(true);
                    forgotConfirm.setVisible(true);
                    forgotResetButton.setEnabled(true);
                    pages.revalidate();
                    pages.repaint();
                    message("OTP generated. Please check the application terminal.");
                } else {
                    message(result);
                }
            } else if (command.equals("resetPassword")) {
                if (!new String(forgotPassword.getPassword()).equals(new String(forgotConfirm.getPassword()))) { message("New passwords do not match."); return; }
                String result = navigator.verifyOTPAndResetPassword(forgotEmail.getText(), forgotOtp.getText(), new String(forgotPassword.getPassword()));
                if (result.isEmpty()) {
                    message("Password changed successfully. Please log in.");
                    forgotEmail.setText(""); forgotOtp.setText(""); forgotPassword.setText(""); forgotConfirm.setText("");
                    forgotOtpLabel.setVisible(false); forgotOtp.setVisible(false);
                    forgotPasswordLabel.setVisible(false); forgotPassword.setVisible(false);
                    forgotConfirmLabel.setVisible(false); forgotConfirm.setVisible(false);
                    forgotResetButton.setEnabled(false);
                    showPage("login");
                } else message(result);
            } else if (command.equals("goRoute")) { refreshChoices(); routeResult.setText(""); showPage("route"); }
            else if (command.equals("goLocations")) { showLocations(); showPage("locations"); }
            else if (command.equals("goAdd")) showPage("add");
            else if (command.equals("findRoute")) {
                String[] result = navigator.findRoute((String) startBox.getSelectedItem(), (String) endBox.getSelectedItem());
                if (result == null) { message("Please select valid locations."); return; }
                routeResult.setText("ROUTE\n" + result[0] + "\n\nDISTANCE\n" + result[1] + " km\n\nESTIMATED TIME\n" + result[2] + " minutes\n\nTRANSPORT\n" + result[3]);
            } else if (command.equals("swap")) {
                int selected = startBox.getSelectedIndex(); startBox.setSelectedIndex(endBox.getSelectedIndex()); endBox.setSelectedIndex(selected);
            } else if (command.equals("saveLocation")) {
                double distance = Double.parseDouble(addDistance.getText().trim());
                int minutes = Integer.parseInt(addMinutes.getText().trim());
                String result = navigator.addLocation(addName.getText(), distance, minutes, addTransport.getText());
                if (result.isEmpty()) { message("Location saved successfully."); refreshChoices(); showLocations(); }
                else message(result);
            } else if (command.equals("refreshLocations")) showLocations();
            else if (command.equals("dashboard")) showPage("dashboard");
            else if (command.equals("logout")) { loginPassword.setText(""); showPage("login"); }
            else if (command.equals("exit")) System.exit(0);
        } catch (NumberFormatException e) { message("Enter valid numbers for distance and minutes."); }
        catch (IOException e) { message("File error: " + e.getMessage()); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                try { Navigator navigator = new Navigator(); new GuiMain(navigator).setVisible(true); }
                catch (IOException e) { JOptionPane.showMessageDialog(null, "Could not start: " + e.getMessage()); }
            }
        });
    }
}
