package poly.edu.config;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import poly.edu.entity.*;
import poly.edu.repository.*;
@Configuration
public class DemoConfig {
    @Bean public BCryptPasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
    @Bean public ApplicationRunner seed(AccountRepository accounts, ConsultantRepository consultants, BCryptPasswordEncoder encoder,@Value("${asm.demo-password:}") String pass){
        return args->{
            if(pass.isBlank())return;
            if(pass.length()<8||pass.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)throw new IllegalArgumentException("ASM_DEMO_PASSWORD: 8+ characters, max 72 bytes");
            for(String role:java.util.List.of("ADMIN","STUDENT","CONSULTANT")){
                String username=role.toLowerCase(java.util.Locale.ROOT);
                if(accounts.existsById(username))continue;
                Account a=new Account();a.setUsername(username);a.setFullname("Demo "+role);a.setEmail(username+"@example.invalid");a.setRole(role);a.setActive(true);a.setPassword(encoder.encode(pass));
                if(role.equals("CONSULTANT"))a.setConsultant(consultants.findByActiveTrue().stream().findFirst().orElseThrow());
                accounts.save(a);
            }
        };
    }
}
