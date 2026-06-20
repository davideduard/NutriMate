package com.example.nutrimate.repositories

import com.example.nutrimate.model.MenuItem
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface MenuItemsRepository : JpaRepository<MenuItem, Long> {

}