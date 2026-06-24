package com.example.nutrimate.services

import com.example.nutrimate.SystemPromptsConstants
import com.example.nutrimate.dtos.MenuExtractionDTO
import com.example.nutrimate.exception.Errors
import com.example.nutrimate.model.LLMMenuItem
import com.example.nutrimate.model.MenuItem
import com.example.nutrimate.model.Restaurant
import com.example.nutrimate.model.toMenuItem
import com.example.nutrimate.repositories.MenuItemsRepository
import com.example.nutrimate.repositories.RestaurantRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import tools.jackson.module.kotlin.jacksonObjectMapper
import tools.jackson.module.kotlin.readValue

@Service
class PDFProcessingService(
    private val restaurantRepository: RestaurantRepository,
    private val menuItemsRepository: MenuItemsRepository,
    private val llmService: LLMService
) : MenuProcessingService {
    companion object {
        private val mapper = jacksonObjectMapper()
        private val logger = LoggerFactory.getLogger(PDFProcessingService::class.java)
    }

    override fun process(files: List<MultipartFile>, restaurantName: String): MenuExtractionDTO {
        logger.info("Starting menu extraction [restaurant=$restaurantName files=${files.size}]")
        try {
            // The vision model reads each attachment in one call (e.g. several photos of one menu).
            val attachments = files.map {
                LLMService.FileAttachment(
                    it.bytes,
                    it.originalFilename ?: "menu",
                    it.contentType ?: "application/pdf"
                )
            }
            val llmResponse = llmService.chatWithFiles(SystemPromptsConstants.EXTRACT_MENU, attachments)
            logger.info("RAW LLM Response: $llmResponse")

            val llmMenuItems: List<LLMMenuItem> = mapper.readValue(extractJsonArray(llmResponse))
            val restaurant = restaurantRepository.findByName(restaurantName)
                ?: restaurantRepository.save(Restaurant().apply { name = restaurantName })

            val menuItems = llmMenuItems.map { it.toMenuItem(restaurant) }
            logger.info("Extracted ${menuItems.size} menu items [restaurant=$restaurantName]")

            menuItemsRepository.saveAll(menuItems)
            logger.info("Menu extraction complete [restaurant=$restaurantName items=${menuItems.size}]")
            return MenuExtractionDTO(menuItems, restaurant)
        } catch (e: Exception) {
            logger.error("Menu extraction failed [restaurant=$restaurantName]: ${e.message}", e)
            throw Errors.MENU_EXTRACT_FAILED
        }
    }

    /**
     * Models often wrap JSON in markdown fences (```json ... ```) or add stray prose,
     * despite the prompt forbidding it. Take only the outermost array so parsing is robust.
     */
    private fun extractJsonArray(response: String): String {
        val start = response.indexOf('[')
        val end = response.lastIndexOf(']')
        return if (start != -1 && end > start) response.substring(start, end + 1) else response
    }
}
