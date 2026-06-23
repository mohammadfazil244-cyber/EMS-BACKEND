package com.example.Authentication.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "Auth")
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class Auth {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String employeeid;
    @Column(unique = true)
    private String email;
    private String password;
    private String name;
    private String role;

    private boolean profileCompleted;




}
