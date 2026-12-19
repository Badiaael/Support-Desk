package com.example.SupportDesk.admin;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.SupportDesk.admin.dto.CreateUserRequest;
import com.example.SupportDesk.admin.dto.UserResponse;
import com.example.SupportDesk.auth.AppUser;
import com.example.SupportDesk.auth.AppUserRepository;
import com.example.SupportDesk.auth.Role;
import com.example.SupportDesk.client.Client;
import com.example.SupportDesk.client.ClientRepository;
import com.example.SupportDesk.shared.error.BusinessValidationException;
import com.example.SupportDesk.shared.error.ConflictException;
import com.example.SupportDesk.shared.error.NotFoundException;

@Service
public class AdminUserService {

    private final AppUserRepository users;
    private final ClientRepository clients;
    private final PasswordEncoder encoder;

    public AdminUserService(AppUserRepository users, ClientRepository clients, PasswordEncoder encoder) {
        this.users = users;
        this.clients = clients;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> list() {
        Map<Long, String> names = clients.findAll().stream().collect(Collectors.toMap(Client::getId, Client::getName));
        return users.findAll(Sort.by("username")).stream().map(u -> UserResponse.from(u, u.getClientId() == null ? null : names.get(u.getClientId()))).toList();
    }

    @Transactional
    public UserResponse create(CreateUserRequest request) {
        String username = request.username().trim();
        if (users.existsByUsername(username)) {
            throw new ConflictException("Cet identifiant est déjà utilisé");
        }

        Long clientId = null;
        if (request.role() == Role.CLIENT) {
            if (request.clientId() == null) {
                throw new BusinessValidationException("clientId", "Un compte client doit être rattaché à un client");
            }
            clients.findById(request.clientId()).orElseThrow(() -> new NotFoundException("Client introuvable : " + request.clientId()));
            clientId = request.clientId();
        }

        AppUser saved = users.save(new AppUser(username, encoder.encode(request.password()), request.role(), clientId));
        return toResponse(saved);
    }

    @Transactional
    public UserResponse setEnabled(Long id, boolean enabled, String currentUsername) {
        AppUser user = find(id);
        if (!enabled && user.getUsername().equals(currentUsername)) {
            throw new ConflictException("Vous ne pouvez pas désactiver votre propre compte");
        }
        user.setEnabled(enabled);
        return toResponse(user);
    }

    @Transactional
    public void resetPassword(Long id, String newPassword) {
        find(id).setPasswordHash(encoder.encode(newPassword));
    }

    @Transactional
    public void delete(Long id, String currentUsername) {
        AppUser user = find(id);
        if (user.getUsername().equals(currentUsername)) {
            throw new ConflictException("Vous ne pouvez pas supprimer votre propre compte");
        }
        users.delete(user);
    }

    private AppUser find(Long id) {
        return users.findById(id).orElseThrow(() -> new NotFoundException("Compte introuvable : " + id));
    }

    private UserResponse toResponse(AppUser user) {
        String clientName = user.getClientId() == null ? null : clients.findById(user.getClientId()).map(Client::getName).orElse(null);
        return UserResponse.from(user, clientName);
    }
}