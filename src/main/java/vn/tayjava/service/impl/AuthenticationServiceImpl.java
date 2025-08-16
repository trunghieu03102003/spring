package vn.tayjava.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import vn.tayjava.controller.request.SignInRequest;
import vn.tayjava.controller.response.TokenRespone;
import vn.tayjava.repository.UserRepository;
import vn.tayjava.service.AuthenticationService;
@Service
@RequiredArgsConstructor
@Slf4j(topic = "AUTHENTICATION-SERVICE")
public class AuthenticationServiceImpl implements AuthenticationService {
    private final AuthenticationManager authenticationManager;
    private final JwtServiceImpl jwtService;
    private final UserRepository userRepository;

    @Override
    public TokenRespone getAccessToken(SignInRequest request) {
        log.info("getAccessToken");
        try {
            Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (AuthenticationException e) {
            log.error("login failed", e.getMessage());
            throw new AccessDeniedException(e.getMessage());
        }
        var user = userRepository.findByUsername(request.getUsername());
        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }
        String accessToken =  jwtService.generateAccessToken(user.getId(),request.getUsername(),user.getAuthorities());
        String refreshToken =  jwtService.generateRefreshToken(user.getId(),request.getUsername(),user.getAuthorities());
        return TokenRespone.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    public TokenRespone getRefreshToken(String request) {
        return null;
    }
}
