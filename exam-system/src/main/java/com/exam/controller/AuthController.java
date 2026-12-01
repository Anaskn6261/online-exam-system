package com.exam.controller;

import com.exam.model.User;
import com.exam.repo.UserRepository;
import com.exam.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor
public class AuthController {
    record Reg(String name, String email, String password) {}
    record Login(String email, String password) {}
    private final UserRepository users;
    private final PasswordEncoder enc;
    private final JwtUtil jwt;

    private Map<String, String> token(User u) {
        return Map.of("token", jwt.generate(u.getEmail(), u.getRole()), "name", u.getName(), "role", u.getRole());
    }

    @PostMapping("/register")
    public Map<String, String> register(@RequestBody Reg r) {
        if (r.name() == null || r.name().isBlank() || r.email() == null || !r.email().contains("@")
                || r.password() == null || r.password().length() < 6)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter name, valid email and password (min 6 chars)");
        if (users.findByEmail(r.email()).isPresent())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already registered");
        User u = new User();
        u.setName(r.name()); u.setEmail(r.email()); u.setPassword(enc.encode(r.password())); u.setRole("STUDENT");
        return token(users.save(u));
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Login l) {
        User u = users.findByEmail(l.email() == null ? "" : l.email()).orElse(null);
        if (u == null || !enc.matches(l.password() == null ? "" : l.password(), u.getPassword()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid email or password");
        return token(u);
    }
}
