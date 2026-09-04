package com.erp.system.config.security;

import com.erp.system.common.util.JwtUtil;
import com.erp.system.persistence.entity.RolesEntity;
import com.erp.system.persistence.entity.UserEntity;
import com.erp.system.persistence.repository.RolesRepository;
import com.erp.system.persistence.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.server.DefaultServerRedirectStrategy;
import org.springframework.security.web.server.ServerRedirectStrategy;
import org.springframework.security.web.server.WebFilterExchange;
import org.springframework.security.web.server.authentication.ServerAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler implements ServerAuthenticationSuccessHandler {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final RolesRepository rolesRepository;
    private final PasswordEncoder passwordEncoder;
    private final ServerRedirectStrategy redirectStrategy = new DefaultServerRedirectStrategy();

    @Value("${app.oauth2.redirect-uri:http://localhost:3000/oauth2/callback}")
    private String redirectUri;

    @Override
    public Mono<Void> onAuthenticationSuccess(WebFilterExchange webFilterExchange, Authentication authentication) {
        if (authentication.getPrincipal() instanceof OAuth2User oAuth2User) {
            String email = oAuth2User.getAttribute("email");
            String name = oAuth2User.getAttribute("name");
            String photo = oAuth2User.getAttribute("picture");

            if (email == null) {
                return Mono.error(new IllegalArgumentException("Email not found from OAuth2 provider"));
            }

            return userRepository.findByEmail(email)
                    .switchIfEmpty(Mono.defer(() -> rolesRepository.findByRoleNameIgnoreCaseAndIsDeleteFalse("DOCTOR")
                            .map(RolesEntity::getUuid)
                            .defaultIfEmpty(UUID.randomUUID())
                            .flatMap(roleId -> {
                                UserEntity newUser = new UserEntity();
                                newUser.setName(name != null ? name : "OAuth User");
                                newUser.setEmail(email);
                                newUser.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
                                newUser.setRoleId(roleId);
                                newUser.setPhoto(photo);
                                newUser.setActive(true);
                                newUser.setCreatedAt(LocalDateTime.now());
                                newUser.setUpdatedAt(LocalDateTime.now());
                                return userRepository.save(newUser);
                            })
                    ))
                    .flatMap(user -> {
                        Mono<String> roleNameMono = user.getRoleId() != null
                                ? rolesRepository.findById(user.getRoleId())
                                        .map(RolesEntity::getRoleName)
                                        .defaultIfEmpty("USER")
                                : Mono.just("USER");

                        return roleNameMono.flatMap(roleName -> {
                            String token = jwtUtil.generateToken(user.getEmail(), roleName);
                            URI targetUri = UriComponentsBuilder.fromUriString(redirectUri)
                                    .queryParam("token", token)
                                    .build()
                                    .toUri();
                            return redirectStrategy.sendRedirect(webFilterExchange.getExchange(), targetUri);
                        });
                    });
        }
        return Mono.empty();
    }
}
