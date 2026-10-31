package com.databridge.security;
import com.databridge.domain.UserAccount;
import java.util.UUID;
public record PrincipalUser(UUID id, String email, UserAccount.Role role) {}

