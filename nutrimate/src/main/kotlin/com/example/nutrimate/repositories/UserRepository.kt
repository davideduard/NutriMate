package com.example.nutrimate.repositories

import com.example.nutrimate.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UserRepository : JpaRepository<User, String> {
    fun findUserByEmail(email: String): User?
}