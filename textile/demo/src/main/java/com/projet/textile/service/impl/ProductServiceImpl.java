package com.projet.textile.service.impl;

import com.projet.textile.dto.request.ProductRequest;
import com.projet.textile.dto.response.ProductResponse;
import com.projet.textile.entity.Product;
import com.projet.textile.exception.ConflictException;
import com.projet.textile.exception.ResourceNotFoundException;
import com.projet.textile.mapper.ProductMapper;
import com.projet.textile.repository.ProductRepository;
import com.projet.textile.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Override
    public ProductResponse create(ProductRequest request) {
        if (this.productRepository.existsByReferenceIgnoreCase(request.getReference())) {
            throw new ConflictException("Un produit existe deja avec la reference : " + request.getReference());
        }
        Product product = this.productMapper.toEntity(request);
        return this.productMapper.toResponse(this.productRepository.save(product));
    }

    @Override
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = this.findEntity(id);
        if (this.productRepository.existsByReferenceIgnoreCaseAndIdNot(request.getReference(), id)) {
            throw new ConflictException("Un produit existe deja avec la reference : " + request.getReference());
        }
        this.productMapper.applyRequest(product, request);
        return this.productMapper.toResponse(this.productRepository.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return this.productMapper.toResponse(this.findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> search(String q, Pageable pageable) {
        Page<Product> page = (q == null || q.isBlank())
                ? this.productRepository.findAll(pageable)
                : this.productRepository.findByNomContainingIgnoreCaseOrReferenceContainingIgnoreCase(q, q, pageable);
        return page.map(this.productMapper::toResponse);
    }

    @Override
    public void delete(Long id) {
        this.productRepository.delete(this.findEntity(id));
    }

    private Product findEntity(Long id) {
        return this.productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit non trouve avec l'id : " + id));
    }
}
