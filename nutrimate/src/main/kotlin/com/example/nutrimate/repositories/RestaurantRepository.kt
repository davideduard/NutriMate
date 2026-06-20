package com.example.nutrimate.repositories

import com.example.nutrimate.model.Restaurant
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface RestaurantRepository : JpaRepository<Restaurant, Long> {
    fun findByName(name: String): Restaurant?
}