package com.example.SupportDesk.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class AdminBootstrapTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private AppUserRepository users;

    @BeforeEach
    void setUp() {
        users = mock(AppUserRepository.class);
    }

    @Test
    void creates_nothing_without_password() {
        new AdminBootstrap(users, encoder, " ").run();
        verify(users, never()).save(any());
    }

    @Test
    void creates_nothing_if_an_admin_exists() {
        when(users.existsByRole(Role.ADMIN)).thenReturn(true);
        new AdminBootstrap(users, encoder, "motdepasse-123").run();
        verify(users, never()).save(any());
    }

    @Test
    void creates_admin_with_hashed_password() {
        new AdminBootstrap(users, encoder, "motdepasse-123").run();

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(users).save(captor.capture());
        AppUser admin = captor.getValue();

        assertThat(admin.getRole()).isEqualTo(Role.ADMIN);
        assertThat(admin.getPasswordHash()).isNotEqualTo("motdepasse-123");
        assertThat(encoder.matches("motdepasse-123", admin.getPasswordHash())).isTrue();
    }
}