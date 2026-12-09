package com.codearena.service;
import com.codearena.dto.Contracts.*;
import com.codearena.entity.Account;
import com.codearena.repository.AccountRepository;
import com.codearena.exception.ApiException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
@Service
public class AuthService {
 private final AccountRepository accounts; private final PasswordEncoder passwords;private final JwtEncoder encoder;
 private final SecureRandom random=new SecureRandom();
 public AuthService(AccountRepository accounts,PasswordEncoder passwords,JwtEncoder encoder){this.accounts=accounts;this.passwords=passwords;this.encoder=encoder;}
 public static String normalize(String s){return s.strip().toLowerCase(Locale.ROOT);}
 private void passwordLength(String value){if(value.getBytes(StandardCharsets.UTF_8).length>72)throw ApiException.bad("Password exceeds 72 UTF-8 bytes");}
 public Profile profile(Account a){return new Profile(a.username(),a.bio(),a.role());}
 @Transactional public Session register(Register r){passwordLength(r.password());return issue(accounts.create(normalize(r.username()),normalize(r.email()),passwords.encode(r.password()),"USER"));}
 @Transactional public Session login(Login r){passwordLength(r.password());Account a=accounts.byEmail(normalize(r.email())).orElseThrow(ApiException::denied);if(!passwords.matches(r.password(),a.passwordHash()))throw ApiException.denied();return issue(a);}
 @Transactional public Session refresh(Refresh r){long id=accounts.consumeRefresh(hash(r.refreshToken())).orElseThrow(ApiException::denied);return issue(accounts.byId(id).orElseThrow(ApiException::denied));}
 public void logout(Refresh r){accounts.revoke(hash(r.refreshToken()));}
 public Profile me(long id){return profile(accounts.byId(id).orElseThrow(ApiException::denied));}
 public Profile publicProfile(String username){var a=accounts.byUsername(normalize(username)).orElseThrow(()->ApiException.missing("User not found"));return new Profile(a.username(),a.bio(),"USER");}
 public Profile update(long id,Bio r){accounts.bio(id,r.bio().strip());return me(id);}
 private Session issue(Account a){Instant now=Instant.now();var claims=JwtClaimsSet.builder().issuer("roadtocode").subject(Long.toString(a.id())).issuedAt(now).expiresAt(now.plusSeconds(900)).claim("role",List.of(a.role())).build();
  String access=encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();
  byte[] bytes=new byte[32];random.nextBytes(bytes);String refresh=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);accounts.saveRefresh(hash(refresh),a.id(),now.plus(Duration.ofDays(7)));return new Session(access,refresh,profile(a));
 }
 private String hash(String s){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));}catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}}
}
