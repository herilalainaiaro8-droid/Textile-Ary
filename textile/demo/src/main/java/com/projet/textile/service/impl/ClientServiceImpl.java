package com.projet.textile.service.impl;

import com.projet.textile.dto.request.ClientRequest;
import com.projet.textile.dto.response.ClientResponse;
import com.projet.textile.entity.Client;
import com.projet.textile.exception.ConflictException;
import com.projet.textile.exception.ResourceNotFoundException;
import com.projet.textile.mapper.ClientMapper;
import com.projet.textile.repository.ClientRepository;
import com.projet.textile.service.ClientService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    public ClientServiceImpl(ClientRepository clientRepository, ClientMapper clientMapper) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
    }

    @Override
    public ClientResponse create(ClientRequest request) {
        if (this.clientRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new ConflictException("Un client existe deja avec l'email : " + request.getEmail());
        }
        Client client = this.clientMapper.toEntity(request);
        return this.clientMapper.toResponse(this.clientRepository.save(client));
    }

    @Override
    public ClientResponse update(Long id, ClientRequest request) {
        Client client = this.findEntity(id);
        if (this.clientRepository.existsByEmailIgnoreCaseAndIdNot(request.getEmail(), id)) {
            throw new ConflictException("Un client existe deja avec l'email : " + request.getEmail());
        }
        this.clientMapper.applyRequest(client, request);
        return this.clientMapper.toResponse(this.clientRepository.save(client));
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResponse getById(Long id) {
        return this.clientMapper.toResponse(this.findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClientResponse> search(String nom, Pageable pageable) {
        Page<Client> page = (nom == null || nom.isBlank())
                ? this.clientRepository.findAll(pageable)
                : this.clientRepository.findByNomContainingIgnoreCase(nom, pageable);
        return page.map(this.clientMapper::toResponse);
    }

    @Override
    public void delete(Long id) {
        Client client = this.findEntity(id);
        if (!client.getOrders().isEmpty()) {
            throw new ConflictException("Impossible de supprimer un client ayant des commandes associees.");
        }
        this.clientRepository.delete(client);
    }

    private Client findEntity(Long id) {
        return this.clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client non trouve avec l'id : " + id));
    }
}
