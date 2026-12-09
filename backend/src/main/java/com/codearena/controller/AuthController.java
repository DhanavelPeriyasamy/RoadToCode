package com.codearena.controller;
import com.codearena.dto.Contracts.*;
import com.codearena.service.AuthService;
import com.codearena.security.PrincipalIds;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api")
public class AuthController {
 private final AuthService auth;
 public AuthController(AuthService auth){this.auth=auth;}
 @PostMapping("/auth/register") @ResponseStatus(HttpStatus.CREATED) public Session register(@Valid @RequestBody Register r){return auth.register(r);}
 @PostMapping("/auth/login") public Session login(@Valid @RequestBody Login r){return auth.login(r);}
 @PostMapping("/auth/refresh") public Session refresh(@Valid @RequestBody Refresh r){return auth.refresh(r);}
 @PostMapping("/auth/logout") @ResponseStatus(HttpStatus.NO_CONTENT) public void logout(@Valid @RequestBody Refresh r){auth.logout(r);}
 @GetMapping("/auth/me") public Profile me(@AuthenticationPrincipal Jwt jwt){return auth.me(PrincipalIds.id(jwt));}
 @PutMapping("/auth/me") public Profile update(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody Bio r){return auth.update(PrincipalIds.id(jwt),r);}
 @GetMapping("/users/{username}") public Profile profile(@PathVariable String username){return auth.publicProfile(username);}
}
