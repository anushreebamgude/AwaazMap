package com.awaazmap.app.service;

import com.awaazmap.app.model.User;
import com.awaazmap.app.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository repo;
    private final PasswordEncoder encoder;
    public UserService(UserRepository repo, PasswordEncoder encoder) { this.repo = repo; this.encoder = encoder; }

    public void register(String name, String email, String phone, String password) {
        if (repo.existsByEmailIgnoreCase(email)) throw new IllegalArgumentException("An account with this email already exists.");
        repo.save(new User(name.trim(), email.trim().toLowerCase(), phone.trim(), encoder.encode(password)));
    }
    public User authenticate(String email, String password) {
        return repo.findByEmailIgnoreCase(email.trim()).filter(u -> encoder.matches(password, u.getPassword())).orElse(null);
    }
}
