package com.codearena.config;
import com.codearena.repository.AccountRepository;
import com.codearena.service.AuthService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.nio.charset.StandardCharsets;
@Configuration
public class AdminBootstrap {
 @Bean ApplicationRunner createAdmin(AccountRepository accounts,PasswordEncoder encoder,@Value("${roadtocode.admin-email}") String email,@Value("${roadtocode.admin-username}") String username,@Value("${roadtocode.admin-password}") String password){
  return args->{if(email.isBlank()&&username.isBlank()&&password.isBlank())return;
   String name=AuthService.normalize(username);String address=AuthService.normalize(email);
   if(!name.matches("[a-z0-9_]{3,24}")||!address.contains("@")||password.length()<12||password.getBytes(StandardCharsets.UTF_8).length>72)throw new IllegalArgumentException("Invalid administrator configuration");
   var existing=accounts.byEmail(address);if(existing.isPresent()){if(!existing.get().role().equals("ADMIN")||!existing.get().username().equals(name))throw new IllegalStateException("Administrator identity conflicts with an existing account");return;}
   accounts.create(name,address,encoder.encode(password),"ADMIN");
  };
 }
}
