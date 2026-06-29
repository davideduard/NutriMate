package com.example.nutrimate.auth

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthFilter(
    private val jwtService: JwtService,
    private val userDetailsService: UserDetailsService
) : OncePerRequestFilter() {

    private val logger = LoggerFactory.getLogger(JwtAuthFilter::class.java)

    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, chain: FilterChain) {
        val token = request.getHeader("Authorization")
            ?.takeIf { it.startsWith("Bearer ") }
            ?.removePrefix("Bearer ")

        if (token != null && SecurityContextHolder.getContext().authentication == null) {
            runCatching { jwtService.extractEmail(token) }
                .onFailure { logger.warn("Invalid JWT token [${request.requestURI}]: ${it.message}") }
                .getOrNull()?.let { email ->
                    val userDetails = userDetailsService.loadUserByUsername(email)
                    UsernamePasswordAuthenticationToken(userDetails, null, userDetails.authorities).also {
                        it.details = WebAuthenticationDetailsSource().buildDetails(request)
                        SecurityContextHolder.getContext().authentication = it
                        logger.debug("Authenticated user [email=$email]")
                    }
                }
        }

        chain.doFilter(request, response)
    }
}
