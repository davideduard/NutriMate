package com.example.nutrimate.controllers

import com.example.nutrimate.dtos.MenuExtractionDTO
import com.example.nutrimate.services.LLMService
import com.example.nutrimate.services.PDFProcessingService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/menu")
class MenuController(
    private val pdfProcessingService: PDFProcessingService,
    private val llmService: LLMService
) {

    @PostMapping("/extract")
    fun extractMenu(
        @RequestParam("file") files: List<MultipartFile>,
        @RequestParam("restaurantName") restaurantName: String
    ): ResponseEntity<MenuExtractionDTO> {
        val result = pdfProcessingService.process(files, restaurantName)
        return ResponseEntity.ok(result)
    }

    @PostMapping("/chat")
    fun chat(@RequestBody body: Map<String, String>): ResponseEntity<Map<String, String>> {
        val prompt = body["prompt"] ?: return ResponseEntity.badRequest().build()
        val response = llmService.chat(prompt)
        return ResponseEntity.ok(mapOf("response" to response))
    }
}
