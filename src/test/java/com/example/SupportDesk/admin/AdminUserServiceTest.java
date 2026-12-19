package com.example.SupportDesk.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.SupportDesk.admin.dto.CreateUserRequest;
import com.example.SupportDesk.auth.AppUser;
import com.example.SupportDesk.auth.AppUserRepository;
import com.example.SupportDesk.auth.Role;
import com.example.SupportDesk.client.ClientRepository;
import com.example.SupportDesk.shared.error.BusinessValidationException;
import com.example.SupportDesk.shared.error.ConflictException;

class AdminUserServiceTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private AppUserRepository users;
    private ClientRepository clients;
    private AdminUserService service;

    @BeforeEach
    void setUp() {
        users = mock(AppUserRepository.class);
        clients = mock(ClientRepository.class);
        service = new AdminUserService(users, clients, encoder);
        when(users.save(any(AppUser.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void creates_a_technician_with_hashed_password_and_no_client() {
        service.create(new CreateUserRequest("tech1", "motdepasse-123", Role.TECHNICIAN, 99L));

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(users).save(captor.capture());
        AppUser saved = captor.getValue();

        assertThat(saved.getRole()).isEqualTo(Role.TECHNICIAN);
        assertThat(saved.getClientId()).isNull();
        assertThat(saved.getPasswordHash()).isNotEqualTo("motdepasse-123");
        assertThat(encoder.matches("motdepasse-123", saved.getPasswordHash())).isTrue();
    }

    @Test
    void client_account_requires_a_client() {
        assertThatThrownBy(() ->
                service.create(new CreateUserRequest("c1", "motdepasse-123", Role.CLIENT, null)))
                .isInstanceOf(BusinessValidationException.class);
        verify(users, never()).save(any());
    }

    @Test
    void duplicate_username_is_refused() {
        when(users.existsByUsername("tech1")).thenReturn(true);

        assertThatThrownBy(() ->
                service.create(new CreateUserRequest("tech1", "motdepasse-123", Role.TECHNICIAN, null)))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void admin_cannot_disable_or_delete_own_account() {
        AppUser me = new AppUser("admin", "x", Role.ADMIN, null);
        when(users.findById(1L)).thenReturn(Optional.of(me));

        assertThatThrownBy(() -> service.setEnabled(1L, false, "admin"))
                .isInstanceOf(ConflictException.class);
        assertThatThrownBy(() -> service.delete(1L, "admin"))
                .isInstanceOf(ConflictException.class);
        verify(users, never()).delete(any());
    }

    @Test
    void admin_can_delete_another_account() {
        AppUser other = new AppUser("tech1", "x", Role.TECHNICIAN, null);
        when(users.findById(2L)).thenReturn(Optional.of(other));

        service.delete(2L, "admin");

        verify(users).delete(other);
    }
}