package com.example.userservice.controller;

import com.example.userservice.dto.RequestCodeDto;
import com.example.userservice.dto.VerifyCodeDto;
import com.example.userservice.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Gera um codigo OTP de 6 digitos, armazena em cache e publica na fila RabbitMQ.
     * O codigo NAO e retornado na resposta (seguranca).
     */
    @PostMapping("/request-code")
    public ResponseEntity<Map<String, String>> requestCode(@Valid @RequestBody RequestCodeDto dto) {
        authService.requestCode(dto.email());
        return ResponseEntity.ok(Map.of("message", "Codigo enviado para " + dto.email()));
    }

    /**
     * Verifica se o codigo informado corresponde ao codigo armazenado em cache para o e-mail.
     */
    @PostMapping("/verify-code")
    public ResponseEntity<Map<String, String>> verifyCode(@Valid @RequestBody VerifyCodeDto dto) {
        boolean valido = authService.verifyCode(dto.email(), dto.code());
        if (valido) {
            return ResponseEntity.ok(Map.of("message", "Codigo valido!"));
        }
        return ResponseEntity.badRequest().body(Map.of("message", "Codigo invalido ou expirado."));
    }
}
