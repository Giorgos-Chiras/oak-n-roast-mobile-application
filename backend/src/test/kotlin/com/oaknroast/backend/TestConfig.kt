package com.oaknroast.backend

import com.oaknroast.backend.user.repository.UserRepository
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Profile
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.http.HttpHeaders
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.access.intercept.AuthorizationFilter
import org.springframework.web.filter.OncePerRequestFilter

@TestConfiguration
@Profile("test")
@EnableMethodSecurity

class TestSecurityConfig(
    private val userRepository: UserRepository
) {

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    fun testSecurityFilterChain(
        http: HttpSecurity,
        testFilter: OncePerRequestFilter
    ): SecurityFilterChain {
        http
            .securityMatcher("/**")
            .csrf { it.disable() }
            .formLogin { it.disable() }
            .httpBasic { it.disable() }
            .logout { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .authorizeHttpRequests { auth ->
                auth.anyRequest().authenticated()
            }
            .addFilterBefore(testFilter, AuthorizationFilter::class.java)

        return http.build()
    }

    @Bean
    fun testFilter(): OncePerRequestFilter {
        return object : OncePerRequestFilter() {
            override fun doFilterInternal(
                request: HttpServletRequest,
                response: HttpServletResponse,
                filterChain: FilterChain
            ) {
                val authHeader = request.getHeader(HttpHeaders.AUTHORIZATION)

                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    val token = authHeader.removePrefix("Bearer ").trim()

                    val (userId, role) = when (token) {
                        "admin-token"    -> Pair("4", "ADMIN")
                        "cashier-token"  -> Pair("5", "CASHIER")
                        "customer-token" -> Pair("1", "CUSTOMER")
                        else -> null
                    } ?: run {
                        filterChain.doFilter(request, response)
                        return
                    }

                    val authentication = UsernamePasswordAuthenticationToken(
                        userId,
                        null,
                        listOf(SimpleGrantedAuthority("ROLE_$role"))
                    )
                    SecurityContextHolder.getContext().authentication = authentication
                }

                filterChain.doFilter(request, response)
            }
        }
    }


}