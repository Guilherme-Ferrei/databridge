package com.databridge.api;

import com.databridge.domain.UserAccount;
import com.databridge.repository.UserRepository;
import com.databridge.security.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users; private final PasswordEncoder passwords; private final JwtService jwt;
    public AuthController(UserRepository users, PasswordEncoder passwords, JwtService jwt) { this.users = users; this.passwords = passwords; this.jwt = jwt; }
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public Session register(@Valid @RequestBody Register request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (users.findByEmailIgnoreCase(email).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        var user = new UserAccount(); user.setEmail(email); user.setName(request.name().trim()); user.setPasswordHash(passwords.encode(request.password()));
        users.save(user); return Session.of(jwt.issue(user), user);
    }
    @PostMapping("/login")
    public Session login(@Valid @RequestBody Login request) {
        var user = users.findByEmailIgnoreCase(request.email()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        if (!passwords.matches(request.password(), user.getPasswordHash())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        return Session.of(jwt.issue(user), user);
    }
    @GetMapping("/me") public UserView me(@AuthenticationPrincipal PrincipalUser principal) {
        var user = users.findById(principal.id()).orElseThrow(); return UserView.of(user);
    }
    public record Register(@NotBlank @Size(max=100) String name, @Email @NotBlank String email, @Size(min=10,max=100) String password) {}
    public record Login(@Email @NotBlank String email, @NotBlank String password) {}
    public record UserView(java.util.UUID id, String name, String email, String role) { static UserView of(UserAccount u){ return new UserView(u.getId(),u.getName(),u.getEmail(),u.getRole().name()); } }
    public record Session(String token, UserView user) { static Session of(String token, UserAccount u){ return new Session(token, UserView.of(u)); } }
}

