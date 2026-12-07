import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        try {
            Navigator navigator = new Navigator();
            navigator.runTerminal();
        } catch (IOException e) {
            System.out.println("Application could not start: " + e.getMessage());
        }
    }
}

