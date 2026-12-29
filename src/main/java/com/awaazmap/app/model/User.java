package com.awaazmap.app.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Existing database has both `name` and `full_name`; populate both.
    @Column(name = "name", nullable = false)
    private String name;
    @Column(name = "full_name")
    private String fullName;
    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false)
    private String password;
    @Column(name = "phone")
    private String phone;
    @Column(nullable = false)
    private String role = "USER";
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public User() {}
    public User(String name, String email, String phone, String password) {
        this.name = name;
        this.fullName = name;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.role = "USER";
        this.createdAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
}
