package com.codearena.security;
import org.springframework.security.oauth2.jwt.Jwt;
public final class PrincipalIds {private PrincipalIds(){} public static long id(Jwt jwt){return Long.parseLong(jwt.getSubject());}}
