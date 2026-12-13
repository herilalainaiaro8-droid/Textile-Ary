package com.projet.textile.mapper;

import com.projet.textile.dto.request.ClientRequest;
import com.projet.textile.dto.response.ClientResponse;
import com.projet.textile.entity.Client;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {

    public Client toEntity(ClientRequest request) {
        Client client = new Client();
        applyRequest(client, request);
        return client;
    }

    public void applyRequest(Client client, ClientRequest request) {
        client.setNom(request.getNom());
        client.setEmail(request.getEmail());
        client.setTelephone(request.getTelephone());
        client.setAdresse(request.getAdresse());
    }

    public ClientResponse toResponse(Client client) {
        if (client == null) return null;
        ClientResponse dto = new ClientResponse();
        dto.setId(client.getId());
        dto.setNom(client.getNom());
        dto.setEmail(client.getEmail());
        dto.setTelephone(client.getTelephone());
        dto.setAdresse(client.getAdresse());
        dto.setNombreCommandes(client.getOrders() != null ? client.getOrders().size() : 0);
        return dto;
    }
}
