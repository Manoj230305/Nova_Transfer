import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordEncoderTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        String password = "alice123";
        String databaseHash = "$2b$12$t84Ve/2IL3ZL3VXBznVsS.VKOxCLyH3HGEM7tebxcjd9tbE8WzSUq";
        String sqlSetupHash = "$2a$12$RZxwLpKJgBjNfVJL..MaCODiLCT.KKKbh7lj4L4c0Rv7UrNFp5Nfa";
        
        System.out.println("Checking 'alice123' against database hash ($2b$): " + encoder.matches(password, databaseHash));
        System.out.println("Checking 'alice123' against sqlSetup hash ($2a$): " + encoder.matches(password, sqlSetupHash));
    }
}
