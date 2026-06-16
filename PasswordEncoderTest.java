import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordEncoderTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        String[] passwords = {"alice123", "bob123", "admin123"};
        String[] usernames = {"alice", "bob", "admin"};
        
        for (int i = 0; i < passwords.length; i++) {
            String encoded = encoder.encode(passwords[i]);
            System.out.println(usernames[i] + ": " + encoded);
            System.out.println("  Verify: " + encoder.matches(passwords[i], encoded));
        }
    }
}
