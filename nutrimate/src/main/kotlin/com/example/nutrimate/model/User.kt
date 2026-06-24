package com.example.nutrimate.model

import jakarta.annotation.Nonnull
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint

@Entity
@Table(name = "app_user")
class User (
    @Id
    @Nonnull
    val username: String,

    @Column(unique = true)
    @Nonnull
    val email: String,

    @Nonnull
    val passwordHash: String
)