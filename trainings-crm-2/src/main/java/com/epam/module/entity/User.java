package com.epam.module.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

@Entity
@Data
@Table(name = "app_user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false)
    @ToString.Exclude
    private String firstName;

    @Column(name = "last_name", nullable = false)
    @ToString.Exclude
    private String lastName;

    @Column(name = "username", nullable = false, unique = true)
    @ToString.Exclude
    private String username;

    @Column(name = "password", nullable = false)
    @ToString.Exclude
    private String password;

    @Column(name = "active", nullable = false)
    private boolean active;
}
