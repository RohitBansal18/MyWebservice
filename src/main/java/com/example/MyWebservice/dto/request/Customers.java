package com.example.MyWebservice.dto.request;

// 3.  Customer Entity (model/Customer.java): Define the table for the "customers" table.
//     This class maps directly to the columns in your database. The annotations
//     (@Entity, @Id, etc.) are crucial for JPA to understand the table structure.

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "customers")
public class Customers {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    private String name;

    @Email
    @NotBlank
    @Column(unique = true)
    private String email;

    @Column(name = "email_verified")
    private boolean emailVerified = false;

    @NotBlank
    @Pattern(regexp = "^\\+\\d{10,15}$", message = "Phone must be in international format starting with +")
    @Column(unique = true)
    private String phone;

    @Column(name = "phone_verified")
    private boolean phoneVerified = false;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt = Instant.now();

    // Getters and Setters for all fields...
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean isEmailVerified() { return emailVerified; }
    public void setEmailVerified(boolean emailVerified) { this.emailVerified = emailVerified; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public boolean isPhoneVerified() { return phoneVerified; }
    public void setPhoneVerified(boolean phoneVerified) { this.phoneVerified = phoneVerified; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}