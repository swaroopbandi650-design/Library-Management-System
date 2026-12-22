package com.library.api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 60)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(nullable = false, length = 20)
    private String role = "LIBRARIAN";

    public User() {}

    public User(String username, String passwordHash, String role) {
        this.username     = username;
        this.passwordHash = passwordHash;
        this.role         = role;
    }

    public Integer getId()                          { return id; }
    public void    setId(Integer id)                { this.id = id; }
    public String  getUsername()                    { return username; }
    public void    setUsername(String username)     { this.username = username; }
    public String  getPasswordHash()                { return passwordHash; }
    public void    setPasswordHash(String hash)     { this.passwordHash = hash; }
    public String  getRole()                        { return role; }
    public void    setRole(String role)             { this.role = role; }
}
