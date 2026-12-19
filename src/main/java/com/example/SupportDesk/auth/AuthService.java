package com.example.SupportDesk.auth;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.SupportDesk.auth.dto.MeResponse;
import com.example.SupportDesk.client.Client;
import com.example.SupportDesk.client.ClientRepository;

@Service
public class AuthService {

    private final ClientRepository clients;

    public AuthService(ClientRepository clients) {
        this.clients = clients;
    }

    @Transactional(readOnly = true)
    public MeResponse me(AppUserPrincipal user) {
        String clientName = user.getClientId() == null ? null
                : clients.findById(user.getClientId()).map(Client::getName).orElse(null);
        return new MeResponse(user.getUsername(), user.getRole(), user.getClientId(), clientName);
    }
}