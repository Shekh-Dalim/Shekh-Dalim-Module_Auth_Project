package com.Dalim_Auth_App.Dalim_Project_Backend.security;

import com.Dalim_Auth_App.Dalim_Project_Backend.helpers.UserHelper;
import com.Dalim_Auth_App.Dalim_Project_Backend.repositories.UserRepository;
import io.jsonwebtoken.*;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {  // TODO this class OncePerRequestFilter give doFilterInternal

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Override
    // TODO The doFilterInternal() method is used to extract and validate the JWT access token, fetch the user details from the database, and set the user's authentication in the SecurityContext before the request reaches the controller.
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {


        String header = request.getHeader("Authorization");  // TODO Extract the JWT token from the incoming HTTP request.
        logger.info("Authorization header : {}", header);

        if (header != null && header.startsWith("Bearer")) {   // TODO agar valid data aa raha hai tab to yee chaliga

            // TODO Extract and validate the JWT token, create an Authentication object, and set it in the SecurityContext.
            String token = header.substring(7);  // Start extracting the string from index 7.(Bearer 23525252)


            try {

                //TODO check for access token
                if (!jwtService.isAccessToken(token)) {
                    // pass the message
                    filterChain.doFilter(request, response);
                    return;
                }

                Jws<Claims> parse = jwtService.parse(token);
                Claims payload = parse.getPayload();

                String userId = payload.getSubject();
                UUID userUuid = UserHelper.parseUUID(userId);

                userRepository.findById(userUuid).ifPresent(user -> {

                    // TODO Check for user enable or not

                    if (user.isEnable()) {

                        // TODO user mil chuka hai database se
                        List<GrantedAuthority> authorities = user.getRoles() == null ? List.of() : user.getRoles().stream().map(role -> new SimpleGrantedAuthority(role.getName())).collect(Collectors.toList());
                        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(user.getEmail(), null, authorities);
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        //TODO final Line: to set the authentication to "security context"
                        if (SecurityContextHolder.getContext().getAuthentication() == null)
                            SecurityContextHolder.getContext().setAuthentication(authentication);
                    }

                });


            } catch (ExpiredJwtException e) {
                request.setAttribute("error", "Token Expired");
//                e.printStackTrace();

            } catch (Exception e) {
                request.setAttribute("error", "Invalid Token");
//                e.printStackTrace();

            }

        }

        // TODO agar token nehi hai to isko age forword kar dega withou setting
        filterChain.doFilter(request, response);


    }

    @Override
    // TODO It checks whether the filter should run or be skipped
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        return request.getRequestURI().startsWith("/api/v1/auth/");
    }
}
