package com.example.userservice.service;

import com.example.userservice.dto.EmailDto;
import com.example.userservice.entity.Role;
import com.example.userservice.entity.RoleName;
import com.example.userservice.entity.User;
import com.example.userservice.producer.UserProducer;
import com.example.userservice.repository.RoleRepository;
import com.example.userservice.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.List;
import java.util.UUID;

@Service
public class AuthService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final CodigoCacheService codigoCacheService;
    private final UserProducer userProducer;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder,
                       CodigoCacheService codigoCacheService,
                       UserProducer userProducer) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.codigoCacheService = codigoCacheService;
        this.userProducer = userProducer;
    }

    public void requestCode(String email) {
        // Busca ou cria usuario temporario
        User user = userRepository.findByEmail(email)
                .orElseGet(() -> criarUsuarioTemporario(email));

        // Gera codigo de 6 digitos
        String codigo = String.format("%06d", RANDOM.nextInt(1_000_000));

        // Armazena no cache
        codigoCacheService.salvar(email, codigo);

        // Monta e publica o DTO na fila
        EmailDto emailDto = new EmailDto(
                email,
                "Seu codigo de acesso",
                "Seu codigo de verificacao e: " + codigo + "\nEle expira em 5 minutos.",
                UUID.randomUUID()
        );

        userProducer.publishMessageEmail(emailDto);
    }

    public boolean verifyCode(String email, String code) {
        String cached = codigoCacheService.buscar(email);
        if (cached != null && cached.equals(code)) {
            codigoCacheService.remover(email); // invalida apos uso
            return true;
        }
        return false;
    }

    private User criarUsuarioTemporario(String email) {
        Role role = roleRepository.findByName(RoleName.ROLE_CUSTOMER)
                .orElseGet(() -> roleRepository.save(new Role(null, RoleName.ROLE_CUSTOMER)));

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString())); // senha aleatoria
        user.setRoles(List.of(role));

        return userRepository.save(user);
    }
}
