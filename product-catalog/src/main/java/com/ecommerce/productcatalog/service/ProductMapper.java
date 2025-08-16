package com.ecommerce.productcatalog.service;

import com.ecommerce.productcatalog.dto.ProductDTO;
import com.ecommerce.productcatalog.dto.ProductAttributeDTO;
import com.ecommerce.productcatalog.dto.ProductImageDTO;
import com.ecommerce.productcatalog.dto.CategoryDTO;
import com.ecommerce.productcatalog.model.Product;
import com.ecommerce.productcatalog.model.ProductAttribute;
import com.ecommerce.productcatalog.model.ProductImage;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper service for converting between product entities and DTOs.
 * This class provides functionality to transform Product entities to ProductDTOs and vice versa,
 * supporting both single object and list conversions.
 * 
 * @author gradlemedium206
 * @version 1.0
 */
@Component
public class ProductMapper {

    private final CategoryMapper categoryMapper;

    /**
     * Constructor with required dependencies
     * 
     * @param categoryMapper for mapping between Category entities and CategoryDTOs
     */
    public ProductMapper(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    /**
     * Convert a Product entity to a ProductDTO
     *
     * @param product the Product entity to convert
     * @return the corresponding ProductDTO, or null if the input is null
     */
    public ProductDTO toDTO(Product product) {
        if (product == null) {
            return null;
        }

        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setSku(product.getSku());
        dto.setPrice(product.getPrice());
        dto.setActive(product.isActive());
        
        // Convert category if present
        if (product.getCategory() != null) {
            dto.setCategory(categoryMapper.toDTO(product.getCategory()));
        }
        
        // Convert attributes if present
        if (product.getAttributes() != null && !product.getAttributes().isEmpty()) {
            List<ProductAttributeDTO> attributeDTOs = product.getAttributes().stream()
                .map(this::mapAttributeToDTO)
                .collect(Collectors.toList());
            dto.setAttributes(attributeDTOs);
        }
        
        // Convert images if present
        if (product.getImages() != null && !product.getImages().isEmpty()) {
            List<ProductImageDTO> imageDTOs = product.getImages().stream()
                .map(this::mapImageToDTO)
                .collect(Collectors.toList());
            dto.setImages(imageDTOs);
        }
        
        return dto;
    }

    /**
     * Convert a ProductDTO to a Product entity
     *
     * @param productDTO the ProductDTO to convert
     * @return the corresponding Product entity, or null if the input is null
     */
    public Product toEntity(ProductDTO productDTO) {
        if (productDTO == null) {
            return null;
        }

        Product product = new Product();
        product.setId(productDTO.getId());
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setSku(productDTO.getSku());
        product.setPrice(productDTO.getPrice());
        product.setActive(productDTO.isActive());
        
        // Convert attributes if present
        if (productDTO.getAttributes() != null && !productDTO.getAttributes().isEmpty()) {
            List<ProductAttribute> attributes = new ArrayList<>();
            for (ProductAttributeDTO attributeDTO : productDTO.getAttributes()) {
                ProductAttribute attribute = mapDTOToAttribute(attributeDTO);
                attribute.setProduct(product);
                attributes.add(attribute);
            }
            product.setAttributes(attributes);
        }
        
        // Convert images if present
        if (productDTO.getImages() != null && !productDTO.getImages().isEmpty()) {
            List<ProductImage> images = new ArrayList<>();
            for (ProductImageDTO imageDTO : productDTO.getImages()) {
                ProductImage image = mapDTOToImage(imageDTO);
                image.setProduct(product);
                images.add(image);
            }
            product.setImages(images);
        }
        
        // Category will need to be set separately as we need the actual entity from the database
        // which should be handled by the service layer
        
        return product;
    }

    /**
     * Convert a list of Product entities to a list of ProductDTOs
     *
     * @param products the list of Product entities to convert
     * @return a list of corresponding ProductDTOs, or an empty list if the input is null
     */
    public List<ProductDTO> toDTOList(List<Product> products) {
        if (products == null) {
            return new ArrayList<>();
        }

        return products.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Update a Product entity using data from a ProductDTO
     * This method only updates fields that are present in the DTO,
     * preserving existing entity data for fields not provided in the DTO.
     *
     * @param product the Product entity to update
     * @param productDTO the ProductDTO containing the new data
     */
    public void updateEntityFromDTO(Product product, ProductDTO productDTO) {
        if (product == null || productDTO == null) {
            return;
        }

        // Update simple fields if they are not null in the DTO
        if (productDTO.getName() != null) {
            product.setName(productDTO.getName());
        }
        
        if (productDTO.getDescription() != null) {
            product.setDescription(productDTO.getDescription());
        }
        
        if (productDTO.getSku() != null) {
            product.setSku(productDTO.getSku());
        }
        
        if (productDTO.getPrice() != null) {
            product.setPrice(productDTO.getPrice());
        }
        
        // Always update boolean fields since they are primitives
        product.setActive(productDTO.isActive());
        
        // Category, attributes, and images require special handling and
        // should typically be managed by the service layer
    }

    /**
     * Helper method to map a ProductAttribute entity to a ProductAttributeDTO
     *
     * @param attribute the ProductAttribute entity
     * @return the corresponding ProductAttributeDTO
     */
    private ProductAttributeDTO mapAttributeToDTO(ProductAttribute attribute) {
        if (attribute == null) {
            return null;
        }
        
        ProductAttributeDTO dto = new ProductAttributeDTO();
        dto.setId(attribute.getId());
        dto.setName(attribute.getName());
        dto.setValue(attribute.getValue());
        dto.setType(attribute.getType());
        return dto;
    }

    /**
     * Helper method to map a ProductAttributeDTO to a ProductAttribute entity
     *
     * @param dto the ProductAttributeDTO
     * @return the corresponding ProductAttribute entity
     */
    private ProductAttribute mapDTOToAttribute(ProductAttributeDTO dto) {
        if (dto == null) {
            return null;
        }
        
        ProductAttribute attribute = new ProductAttribute();
        attribute.setId(dto.getId());
        attribute.setName(dto.getName());
        attribute.setValue(dto.getValue());
        attribute.setType(dto.getType());
        return attribute;
    }

    /**
     * Helper method to map a ProductImage entity to a ProductImageDTO
     *
     * @param image the ProductImage entity
     * @return the corresponding ProductImageDTO
     */
    private ProductImageDTO mapImageToDTO(ProductImage image) {
        if (image == null) {
            return null;
        }
        
        ProductImageDTO dto = new ProductImageDTO();
        dto.setId(image.getId());
        dto.setUrl(image.getUrl());
        dto.setPrimary(image.isPrimary());
        dto.setTitle(image.getTitle());
        dto.setAltText(image.getAltText());
        return dto;
    }

    /**
     * Helper method to map a ProductImageDTO to a ProductImage entity
     *
     * @param dto the ProductImageDTO
     * @return the corresponding ProductImage entity
     */
    private ProductImage mapDTOToImage(ProductImageDTO dto) {
        if (dto == null) {
            return null;
        }
        
        ProductImage image = new ProductImage();
        image.setId(dto.getId());
        image.setUrl(dto.getUrl());
        image.setPrimary(dto.isPrimary());
        image.setTitle(dto.getTitle());
        image.setAltText(dto.getAltText());
        return image;
    }
    
    /**
     * TODO: Add support for more complex product structures like variations
     * and recommendations in the mapping process
     */
    
    /**
     * FIXME: The current implementation doesn't handle circular dependencies well.
     * Consider implementing a mapping context to prevent infinite recursion.
     */
}