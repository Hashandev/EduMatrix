package com.edumatrix.backend.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.edumatrix.backend.model.User;
import com.edumatrix.backend.repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Runs once for every request.
// If the request has a valid "Authorization: Bearer <token>" header,
// it tells Spring Security who the logged-in user is.
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, UserRepository userRepository) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    // Check the token, then pass the request on to the next step
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7); // remove "Bearer "
            if (jwtUtil.validateToken(token)) {
                setLoggedInUser(token);
            }
        }

        // No token or a bad token: we do nothing here.
        // SecurityConfig will then answer 401 for protected endpoints.
        filterChain.doFilter(request, response);
    }

    // Find the user from the token and save them as "logged in" for this request
    private void setLoggedInUser(String token) {
        String userId = jwtUtil.getUserIdFromToken(token);
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return; // the user was deleted after the token was made
        }

        // Spring expects roles to start with "ROLE_" (ROLE_STUDENT or ROLE_ADMIN)
        List<SimpleGrantedAuthority> authorities =
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole()));

        // principal = user id, credentials = null (no password needed, the token is the proof)
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(user.getId(), null, authorities);

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
