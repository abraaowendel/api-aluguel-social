package com.api.aluguelsocial.controllers;

import com.api.aluguelsocial.exceptions.UnauthorizedException;
import com.api.aluguelsocial.models.dto.AuthResponseDTO;
import com.api.aluguelsocial.models.dto.LoginRequestDTO;
import com.api.aluguelsocial.models.dto.RefreshTokenRequestDTO;
import com.api.aluguelsocial.models.dto.UsuarioDTO;
import com.api.aluguelsocial.security.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@RequestBody @Valid LoginRequestDTO dto,
                                                HttpServletRequest request) {
        AuthResponseDTO resposta = authService.login(dto, request.getRemoteAddr());
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(resposta);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDTO> refresh(@RequestBody @Valid RefreshTokenRequestDTO dto) {
        AuthResponseDTO resposta = authService.refresh(dto);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(resposta);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody @Valid RefreshTokenRequestDTO dto) {
        authService.logout(dto);
        return ResponseEntity.noContent()
                .cacheControl(CacheControl.noStore())
                .build();
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioDTO> usuarioAtual(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Autenticação necessária.");
        }
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(authService.usuarioAtual(authentication.getName()));
    }
}