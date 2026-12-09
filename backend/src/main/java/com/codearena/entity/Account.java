package com.codearena.entity;
public record Account(long id, String username, String email, String passwordHash, String role, String bio) {}
