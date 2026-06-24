package com.example.nutrimate.auth

import com.example.nutrimate.exception.AppException
import com.example.nutrimate.model.User
import com.example.nutrimate.repositories.UserRepository
import com.example.nutrimate.utils.PasswordValidator
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.crypto.password.PasswordEncoder
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import org.springframework.web.bind.annotation.*

data class RegisterRequest(
    @field:NotBlank val username: String,
    @field:Email @field:NotBlank val email: String,
    val password: String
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
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@Valid @RequestBody req: RegisterRequest): AuthResponse {
        PasswordValidator.validate(req.password)

        if (userRepository.findUserByEmail(req.email) != null)
            throw AppException(HttpStatus.CONFLICT, "Email already in use")

        val user = User(
            username = req.username,
            email = req.email,
            passwordHash = passwordEncoder.encode(req.password)!!
        )
        userRepository.save(user)
        return AuthResponse(jwtService.generateToken(user.email))
    }

    @PostMapping("/login")
    fun login(@RequestBody req: LoginRequest): AuthResponse {
        authenticationManager.authenticate(UsernamePasswordAuthenticationToken(req.email, req.password))
        return AuthResponse(jwtService.generateToken(req.email))
    }
}
