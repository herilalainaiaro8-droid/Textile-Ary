package com.projet.textile.service;

import com.projet.textile.dto.request.ProductRequest;
import com.projet.textile.dto.response.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {
    ProductResponse create(ProductRequest request);
    ProductResponse update(Long id, ProductRequest request);
    ProductResponse getById(Long id);
    Page<ProductResponse> search(String q, Pageable pageable);
    void delete(Long id);
}
