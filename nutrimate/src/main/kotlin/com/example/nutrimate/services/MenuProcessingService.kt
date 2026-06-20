package com.example.nutrimate.services

import com.example.nutrimate.dtos.MenuExtractionDTO
import org.springframework.web.multipart.MultipartFile

interface MenuProcessingService {
    fun process(files: List<MultipartFile>, restaurantName: String): MenuExtractionDTO
}