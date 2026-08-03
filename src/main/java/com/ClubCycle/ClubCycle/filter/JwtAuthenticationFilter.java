package com.ClubCycle.ClubCycle.filter;

import com.ClubCycle.ClubCycle.entity.UserEntity;
import com.ClubCycle.ClubCycle.repository.UserRepositry;
import com.ClubCycle.ClubCycle.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;
import java.util.stream.Collectors;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserRepositry userRepository;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, UserRepositry userRepository) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            try {
                username = jwtUtil.extractUsername(token);
            } catch (Exception e) {
                // Token invalid
            }
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            Optional<UserEntity> userOpt = userRepository.findByUsername(username);

            if (userOpt.isPresent() && jwtUtil.isTokenValid(token)) {
                UserEntity user = userOpt.get();

                AuthenticatedUserPrincipal principal =
                        new AuthenticatedUserPrincipal(user.getId(), user.getUsername());

                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        user.getRoles().stream()
                                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getRoleEnum().name()))
                                .collect(Collectors.toList())
                );

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        
        filterChain.doFilter(request, response);
    }

    private static final class AuthenticatedUserPrincipal implements java.security.Principal {
        private final java.util.UUID id;
        private final String name;

        private AuthenticatedUserPrincipal(java.util.UUID id, String name) {
            this.id = id;
            this.name = name;
        }

        public java.util.UUID getId() {
            return id;
        }

        @Override
        public String getName() {
            return name;
        }
    }
}
