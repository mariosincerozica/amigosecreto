package com.familiaikeno.amigosecreto.model;

import jakarta.persistence.*;

@Entity
@Table(name = "app_users", schema = "amigosecreto")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // 1. ID autoincremental (BIGSERIAL no PostgreSQL)

    @Column(nullable = false, unique = true)
    private String username; // 2. Login

    @Column(name = "password_hash", nullable = false)
    private String passwordHash; // 3. Senha criptografada com BCrypt

    @Column(nullable = true)
    private String amigo_id; // 3. amigo id

    protected AppUser() {}

    public AppUser(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getAmigo_id() { return amigo_id;  }


    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setAmigo_id(String amigo_id) {
        this.amigo_id = amigo_id;
    }
}
