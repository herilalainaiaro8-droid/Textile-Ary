package com.projet.textile.service;

import com.projet.textile.dto.request.UserRequest;
import com.projet.textile.dto.response.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    UserResponse create(UserRequest request);
    UserResponse update(Long id, UserRequest request, String currentUsername);
    UserResponse getById(Long id);
    Page<UserResponse> search(String username, Pageable pageable);
    void delete(Long id, String currentUsername);
}
