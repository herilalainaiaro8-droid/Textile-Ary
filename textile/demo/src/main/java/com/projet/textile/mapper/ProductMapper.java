package com.projet.textile.mapper;

import com.projet.textile.dto.request.ProductRequest;
import com.projet.textile.dto.response.ProductResponse;
import com.projet.textile.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toEntity(ProductRequest request) {
        Product product = new Product();
        applyRequest(product, request);
        return product;
    }

    public void applyRequest(Product product, ProductRequest request) {
        product.setReference(request.getReference());
        product.setNom(request.getNom());
        product.setTypeTissu(request.getTypeTissu());
        product.setPrixUnitaire(request.getPrixUnitaire());
    }

    public ProductResponse toResponse(Product product) {
        if (product == null) return null;
        ProductResponse dto = new ProductResponse();
        dto.setId(product.getId());
        dto.setReference(product.getReference());
        dto.setNom(product.getNom());
        dto.setTypeTissu(product.getTypeTissu());
        dto.setPrixUnitaire(product.getPrixUnitaire());
        return dto;
    }
}
