import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.security.SecureRandom;

public class Navigator {
    private final Path usersFile = Paths.get("data", "users.txt");
    private final Path locationsFile = Paths.get("data", "locations.txt");
    private final List<Location> locations = new ArrayList<Location>();
    private final Map<String, OtpRecord> activeOtps = new HashMap<String, OtpRecord>();
    private final SecureRandom random = new SecureRandom();
    private static final long OTP_LIFETIME = 2 * 60 * 1000;
    private static final int MAX_OTP_ATTEMPTS = 3;

    private static class OtpRecord {
        String code;
        long expiresAt;
        int attempts;

        OtpRecord(String code, long expiresAt) {
            this.code = code;
            this.expiresAt = expiresAt;
            this.attempts = 0;
        }
    }

    public Navigator() throws IOException {
        Files.createDirectories(Paths.get("data"));
        if (Files.notExists(usersFile)) Files.createFile(usersFile);
        if (Files.notExists(locationsFile)) createSampleLocations();
        loadLocations();
    }

    private void createSampleLocations() throws IOException {
        List<String> rows = new ArrayList<String>();
        rows.add("Chowk Bazaar|3.5|14|Bus / CNG");
        rows.add("Agrabad|8.0|30|Bus / CNG");
        rows.add("Ekekhan|4.2|18|CNG");
        rows.add("Government City College (GC)|5.0|20|Bus / CNG");
        rows.add("Muradpur|6.2|24|Bus / CNG");
        Files.write(locationsFile, rows, StandardCharsets.UTF_8);
    }

    private void loadLocations() throws IOException {
        locations.clear();
        List<String> rows = Files.readAllLines(locationsFile, StandardCharsets.UTF_8);
        for (String row : rows) {
            String[] part = row.split("\\|", -1);
            if (part.length != 4 || part[0].trim().isEmpty()) continue;
            try {
                double distance = Double.parseDouble(part[1]);
                int minutes = Integer.parseInt(part[2]);
                if (Double.isFinite(distance) && distance > 0 && minutes > 0)
                    locations.add(new Location(part[0], distance, minutes, part[3]));
            } catch (NumberFormatException ignored) {
        
            }
        }
    }

    public List<Location> getLocations() {
        List<Location> result = new ArrayList<Location>();
        result.add(new Location("USTC", 0, 0, "Starting point"));
        result.addAll(locations);
        return result;
    }

    public String addLocation(String name, double distanceKm, int minutes, String transport) throws IOException {
        name = name.trim();
        transport = transport.trim();
        if (name.isEmpty() || name.equalsIgnoreCase("USTC") || name.contains("|")) return "Enter a valid location name.";
        if (distanceKm <= 0 || !Double.isFinite(distanceKm) || minutes <= 0) return "Distance and minutes must be greater than zero.";
        if (transport.isEmpty() || transport.contains("|")) return "Enter a transport type.";
        for (Location location : locations)
            if (location.getName().equalsIgnoreCase(name)) return "This location already exists.";
        Location location = new Location(name, distanceKm, minutes, transport);
        locations.add(location);
        saveLocations();
        return "";
    }

    private void saveLocations() throws IOException {
        List<String> rows = new ArrayList<String>();
        for (Location location : locations) {
            rows.add(location.getName() + "|" + location.getDistanceFromUstc() + "|" +
                location.getMinutesFromUstc() + "|" + location.getTransport());
        }
        Files.write(locationsFile, rows, StandardCharsets.UTF_8);
    }

    
    public String[] findRoute(String startName, String endName) {
        Location start = findLocation(startName);
        Location end = findLocation(endName);
        if (start == null || end == null) return null;
        if (start.getName().equalsIgnoreCase(end.getName()))
            return new String[] { start.getName(), "0.0", "0", "No travel needed" };
        double distance = start.getDistanceFromUstc() + end.getDistanceFromUstc();
        int minutes = start.getMinutesFromUstc() + end.getMinutesFromUstc();
        String route;
        String transport;
        if (start.getName().equalsIgnoreCase("USTC")) {
            route = "USTC -> " + end.getName();
            transport = end.getTransport();
        }
        
        else if (end.getName().equalsIgnoreCase("USTC")) {
            route = start.getName() + " -> USTC";
            transport = start.getTransport();
        } else {
            route = start.getName() + " -> USTC -> " + end.getName();
            transport = start.getTransport() + " then " + end.getTransport();
        }
        return new String[] { route, String.format(java.util.Locale.US, "%.2f", distance),
            String.valueOf(minutes), transport };
    }

    private Location findLocation(String name) {
        if (name == null) return null;
        if (name.equalsIgnoreCase("USTC")) return new Location("USTC", 0, 0, "Starting point");
        for (Location location : locations)
            if (location.getName().equalsIgnoreCase(name.trim())) return location;
        return null;
    }

    public String register(String username, String email, String password, String question, String answer) throws IOException {
        username = username.trim(); email = email.trim().toLowerCase(Locale.ROOT);
        if (username.isEmpty() || email.isEmpty() || question.isEmpty() || answer.trim().isEmpty()) return "Complete every field.";
        if (username.contains("|") || email.contains("|") || password.contains("|") || question.contains("|") || answer.contains("|")) return "The | character is not allowed.";
        if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) return "Enter a valid email address.";
        if (password.contains("|")) return "The | character is not allowed in a password.";
        if (!passwordStrong(password)) return passwordRuleMessage(password);
        for (String row : Files.readAllLines(usersFile, StandardCharsets.UTF_8)) {
            String[] part = row.split("\\|", -1);
            if (part.length == 5 && (part[0].equalsIgnoreCase(username) || part[1].equalsIgnoreCase(email)))
                return "That username or email is already registered.";
        }
        List<String> rows = new ArrayList<String>();
        rows.add(username + "|" + email + "|" + password + "|" + question + "|" + answer.trim());
        Files.write(usersFile, rows, StandardCharsets.UTF_8, java.nio.file.StandardOpenOption.APPEND);
        return "";
    }

    public boolean login(String email, String password) throws IOException {
        for (String row : Files.readAllLines(usersFile, StandardCharsets.UTF_8)) {
            String[] part = row.split("\\|", -1);
            if (part.length == 5 && part[1].equalsIgnoreCase(email.trim()) && part[2].equals(password)) return true;
        }
        return false;
    }

    public String getSecurityQuestion(String email) throws IOException {
        for (String row : Files.readAllLines(usersFile, StandardCharsets.UTF_8)) {
            String[] part = row.split("\\|", -1);
            if (part.length == 5 && part[1].equalsIgnoreCase(email.trim())) return part[3];
        }
        return null;
    }

    public String resetPassword(String email, String answer, String newPassword) throws IOException {
        if (newPassword.contains("|")) return "The | character is not allowed in a password.";
        if (!passwordStrong(newPassword)) return passwordRuleMessage(newPassword);
        List<String> rows = Files.readAllLines(usersFile, StandardCharsets.UTF_8);
        boolean found = false;
        for (int i = 0; i < rows.size(); i++) {
            String[] part = rows.get(i).split("\\|", -1);
            if (part.length == 5 && part[1].equalsIgnoreCase(email.trim())) {
                found = true;
                if (!part[4].equalsIgnoreCase(answer.trim())) return "Security answer is incorrect.";
                part[2] = newPassword;
                rows.set(i, String.join("|", part));
                break;
            }
        }
        if (!found) return "Email address was not found.";
        Files.write(usersFile, rows, StandardCharsets.UTF_8);
        return "";
    }


    /** Creates a six-digit OTP for a registered email and prints it in the terminal. */
    public String generateOTP(String email) throws IOException {
        String key = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (key.isEmpty()) return "Enter your registered email address.";

        boolean emailFound = false;
        for (String row : Files.readAllLines(usersFile, StandardCharsets.UTF_8)) {
            String[] part = row.split("\\|", -1);
            if (part.length >= 3 && part[1].equalsIgnoreCase(key)) {
                emailFound = true;
                break;
            }
        }
        if (!emailFound) return "Email address was not found.";

        String code = String.format(java.util.Locale.US, "%06d", random.nextInt(1000000));
        activeOtps.put(key, new OtpRecord(code, System.currentTimeMillis() + OTP_LIFETIME));
        System.out.println("\n========== USTC PASSWORD RESET OTP ==========");
        System.out.println("Registered email: " + key);
        System.out.println("YOUR OTP: " + code);
        System.out.println("This OTP expires in 2 minutes and allows 3 attempts.");
        System.out.println("=============================================\n");
        return "";
    }

    
    public String verifyOTPAndResetPassword(String email, String otp, String newPassword) throws IOException {
        String key = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        OtpRecord record = activeOtps.get(key);
        if (record == null) return "No active OTP. Please generate a new OTP.";
        if (System.currentTimeMillis() > record.expiresAt) {
            activeOtps.remove(key);
            return "OTP expired. Please generate a new OTP.";
        }
        if (otp == null || !record.code.equals(otp.trim())) {
            record.attempts++;
            int remaining = MAX_OTP_ATTEMPTS - record.attempts;
            if (remaining <= 0) {
                activeOtps.remove(key);
                return "Three incorrect attempts used. Please generate a new OTP.";
            }
            return "Incorrect OTP. " + remaining + " attempt(s) remaining.";
        }
        if (newPassword == null || newPassword.contains("|"))
            return "The | character is not allowed in a password.";
        if (!passwordStrong(newPassword)) return passwordRuleMessage(newPassword);

        List<String> rows = Files.readAllLines(usersFile, StandardCharsets.UTF_8);
        boolean found = false;
        for (int i = 0; i < rows.size(); i++) {
            String[] part = rows.get(i).split("\\|", -1);
            if (part.length >= 3 && part[1].equalsIgnoreCase(key)) {
                part[2] = newPassword;
                rows.set(i, String.join("|", part));
                found = true;
                break;
            }
        }
        if (!found) {
            activeOtps.remove(key);
            return "Email address was not found.";
        }
        Files.write(usersFile, rows, StandardCharsets.UTF_8);
        activeOtps.remove(key);
        return "";
    }

    public boolean passwordStrong(String password) {
        return password.length() >= 8 && password.matches(".*[A-Z].*") &&
            password.matches(".*[0-9].*") && password.matches(".*[^A-Za-z0-9].*");
    }

    private String passwordRuleMessage(String password) {
        List<String> missing = new ArrayList<String>();
        if (password.length() < 8) missing.add("at least 8 characters");
        if (!password.matches(".*[A-Z].*")) missing.add("one uppercase letter");
        if (!password.matches(".*[0-9].*")) missing.add("one number");
        if (!password.matches(".*[^A-Za-z0-9].*")) missing.add("one special character");
        return "Password needs: " + String.join(", ", missing) + ".";
    }

    // ---------------- TERMINAL VERSION ----------------
    public void runTerminal() {
        Scanner input = new Scanner(System.in);
        boolean running = true;
        while (running) {
            System.out.println("\n===== USTC CITY NAVIGATOR =====");
            System.out.println("1. Login  2. Register  3. Forgot Password  0. Exit");
            String choice = ask(input, "Choose: ");
            if (choice.equals("0")) running = false;
            else if (choice.equals("1")) terminalLogin(input);
            else if (choice.equals("2")) terminalRegister(input);
            else if (choice.equals("3")) terminalForgot(input);
            else System.out.println("Choose 0, 1, 2 or 3.");
        }
        System.out.println("Thank you.");
    }

    private void terminalRegister(Scanner input) {
        System.out.println("\n--- REGISTER (type 0 to go back) ---");
        String username = ask(input, "Username: "); if (username.equals("0")) return;
        String email = ask(input, "Email: "); if (email.equals("0")) return;
        String password = ask(input, "Password: "); if (password.equals("0")) return;
        String question = ask(input, "Security question (e.g. First school?): "); if (question.equals("0")) return;
        String answer = ask(input, "Security answer: "); if (answer.equals("0")) return;
        try { String result = register(username, email, password, question, answer); System.out.println(result.isEmpty() ? "Registration successful." : result); }
        catch (IOException e) { System.out.println("Could not save account: " + e.getMessage()); }
    }

    private void terminalLogin(Scanner input) {
        System.out.println("\n--- LOGIN (type 0 to go back) ---");
        String email = ask(input, "Email: "); if (email.equals("0")) return;
        String password = ask(input, "Password: "); if (password.equals("0")) return;
        try { if (login(email, password)) terminalDashboard(input); else System.out.println("Incorrect email or password."); }
        catch (IOException e) { System.out.println("Login error: " + e.getMessage()); }
    }

    private void terminalForgot(Scanner input) {
        System.out.println("\n--- FORGOT PASSWORD (type 0 to go back) ---");
        String email = ask(input, "Registered email: ");
        if (email.equals("0")) return;
        try {
            String result = generateOTP(email);
            if (!result.isEmpty()) {
                System.out.println(result);
                return;
            }
            String otp = ask(input, "Enter the OTP printed above: ");
            if (otp.equals("0")) return;
            String password = ask(input, "New password: ");
            if (password.equals("0")) return;
            String confirm = ask(input, "Confirm new password: ");
            if (confirm.equals("0")) return;
            if (!password.equals(confirm)) {
                System.out.println("Passwords do not match.");
                return;
            }
            result = verifyOTPAndResetPassword(email, otp, password);
            System.out.println(result.isEmpty() ? "Password updated successfully. Please log in." : result);
        } catch (IOException e) {
            System.out.println("Password reset error: " + e.getMessage());
        }
    }

    private void terminalDashboard(Scanner input) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n===== DASHBOARD =====");
            System.out.println("1. Find route  2. View locations  3. Add location  4. Logout");
            String choice = ask(input, "Choose: ");
            if (choice.equals("1")) terminalRoute(input);
            else if (choice.equals("2")) printLocations();
            else if (choice.equals("3")) terminalAddLocation(input);
            else if (choice.equals("4") || choice.equals("0")) loggedIn = false;
            else System.out.println("Choose 1, 2, 3 or 4.");
        }
    }

    private void terminalRoute(Scanner input) {
        List<Location> list = getLocations();
        System.out.println("\nSelect a starting location:");
        for (int i = 0; i < list.size(); i++) System.out.println((i + 1) + ". " + list.get(i).getName());
        int start = readPlaceNumber(input, list.size()); if (start == 0) return;
        System.out.println("Select a destination:");
        for (int i = 0; i < list.size(); i++) System.out.println((i + 1) + ". " + list.get(i).getName());
        int end = readPlaceNumber(input, list.size()); if (end == 0) return;
        showRoute(list.get(start - 1).getName(), list.get(end - 1).getName());
    }

    private int readPlaceNumber(Scanner input, int total) {
        while (true) {
            String value = ask(input, "Enter number (0 to go back): ");
            if (value.equals("0")) return 0;
            try {
                int number = Integer.parseInt(value);
                if (number >= 1 && number <= total) return number;
            } catch (NumberFormatException ignored) { }
            System.out.println("Choose a number from 1 to " + total + ".");
        }
    }

    private void terminalAddLocation(Scanner input) {
        String name = ask(input, "New place name (0 to go back): "); if (name.equals("0")) return;
        String kmText = ask(input, "Distance from USTC in km (0 to go back): "); if (kmText.equals("0")) return;
        String minuteText = ask(input, "Travel time from USTC in minutes (0 to go back): "); if (minuteText.equals("0")) return;
        String transport = ask(input, "Transport (0 to go back): "); if (transport.equals("0")) return;
        try {
            double km = Double.parseDouble(kmText);
            int minutes = Integer.parseInt(minuteText);
            String result = addLocation(name, km, minutes, transport);
            System.out.println(result.isEmpty() ? "Location saved." : result);
        } catch (NumberFormatException e) { System.out.println("Enter valid numbers."); }
        catch (IOException e) { System.out.println("Could not save location."); }
    }

    private void printLocations() {
        System.out.println("\nLocations (distances are DEMONSTRATION VALUES; replace with measured values):");
        for (Location location : getLocations())
            System.out.printf("%-18s %6.2f km  %3d min  %s%n", location.getName(), location.getDistanceFromUstc(), location.getMinutesFromUstc(), location.getTransport());
    }

    private void showRoute(String start, String end) {
        String[] result = findRoute(start, end);
        if (result == null) { System.out.println("Location not found. Select a name from the list."); return; }
        System.out.println("\nROUTE: " + result[0]);
        System.out.println("DISTANCE: " + result[1] + " km");
        System.out.println("ESTIMATED TIME: " + result[2] + " minutes");
        System.out.println("TRANSPORT: " + result[3]);
    }

    private String ask(Scanner input, String message) {
        System.out.print(message);
        return input.nextLine().trim();
    }
}
