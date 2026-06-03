package com.raza.jobportal.security;

import com.raza.jobportal.entity.User;
import com.raza.jobportal.exception.ResourceNotFoundException;
import com.raza.jobportal.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


//Without this filter:
//Spring cannot identify logged-in user
//JWT token is useless

//This filter connects:
//JWT ↔ Spring Security
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {//Run this filter once for every request
    @Autowired
    private JWTService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)throws IOException, ServletException {
        String authHeader = request.getHeader("Authorization");

        if(authHeader == null || !authHeader.startsWith("Bearer ")){//Skip JWT authentication ,, Continue request
           filterChain.doFilter(request,response);//Passes request to: next filter OR controller
           return;
        }

        String token = authHeader.substring(7);
        //System.out.println(token);
        String email = jwtService.extractMail(token);
        //System.out.println(email);
        if(email != null && SecurityContextHolder //Spring Security stores logged-in user here.
                .getContext()
                .getAuthentication() == null){//Avoid duplicate authentication.
            if(jwtService.isTokenValid(token,email)){
                String role = jwtService.extractRole(token);
                User user = userRepository.findByEmail(email).orElse(null);
                List<GrantedAuthority> authorities =  List.of(new SimpleGrantedAuthority("ROLE_"+role));

                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(email, null,authorities);//email->logged-in user,,,,, null->password not needed,,,,, authorities->roles/permissions,,,,,,Collections.emptyList() Currently: No roles assigned ,,,,Later: ROLE_ADMIN, ROLE_USER
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));//Adds request information: IP address , session info
                SecurityContextHolder.getContext().setAuthentication(authToken);//This tells Spring: User is authenticated

            }
        }
        filterChain.doFilter(request,response);
    }

}
