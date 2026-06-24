package com.example.nutrimate.auth

import com.example.nutrimate.exception.Errors
import com.example.nutrimate.model.User
import com.example.nutrimate.repositories.UserRepository
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.*

data class RegisterRequest(
    @field:NotBlank val username: String,
    @field:Email @field:NotBlank val email: String,
    @field:NotBlank @field:Size(min = 8) val password: String
)
data class LoginRequest(val email: String, val password: String)
data class AuthResponse(val token: String)

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val authenticationManager: AuthenticationManager,
    private val jwtService: JwtService
) {
    private val logger = LoggerFactory.getLogger(AuthController::class.java)

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@Valid @RequestBody req: RegisterRequest): AuthResponse {
        logger.info("Registration attempt for email=${req.email} username=${req.username}")

        if (userRepository.findUserByEmail(req.email) != null) {
            logger.warn("Registration conflict: email already in use [email=${req.email}]")
            throw Errors.EMAIL_IN_USE
        }
        if (userRepository.findUserByUsername(req.username) != null) {
            logger.warn("Registration conflict: username already in use [username=${req.username}]")
            throw Errors.USERNAME_IN_USE
        }

        val user = User(
            username = req.username,
            email = req.email,
            passwordHash = passwordEncoder.encode(req.password)!!
        )
        try {
            userRepository.save(user)
        } catch (e: Exception) {
            logger.error("Failed to save user [email=${req.email}]: ${e.message}", e)
            throw Errors.REGISTRATION_FAILED
        }

        logger.info("User registered successfully [email=${req.email}]")
        return AuthResponse(jwtService.generateToken(user.email))
    }

    @PostMapping("/login")
    fun login(@RequestBody req: LoginRequest): AuthResponse {
        logger.info("Login attempt [email=${req.email}]")
        authenticationManager.authenticate(UsernamePasswordAuthenticationToken(req.email, req.password))
        logger.info("Login successful [email=${req.email}]")
        return AuthResponse(jwtService.generateToken(req.email))
    }
}
