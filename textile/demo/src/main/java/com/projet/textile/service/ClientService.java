package com.projet.textile.service;

import com.projet.textile.dto.request.ClientRequest;
import com.projet.textile.dto.response.ClientResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClientService {
    ClientResponse create(ClientRequest request);
    ClientResponse update(Long id, ClientRequest request);
    ClientResponse getById(Long id);
    Page<ClientResponse> search(String nom, Pageable pageable);
    void delete(Long id);
}
