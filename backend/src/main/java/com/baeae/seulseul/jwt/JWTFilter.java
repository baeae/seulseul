package com.baeae.seulseul.jwt;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JWTFilter extends OncePerRequestFilter {
    private final JWTUtil jwtUtil;

    public JWTFilter(JWTUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");
        if(authorization == null || !authorization.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
          return;
        }

        String token = authorization.substring(7);
        try {
            Long memberId = jwtUtil.getMemberId(token);
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(memberId,
                    null, List.of());
            SecurityContextHolder.getContext().setAuthentication(auth);
        } catch (JwtException e) {

        }



        filterChain.doFilter(request, response);




    }
}
