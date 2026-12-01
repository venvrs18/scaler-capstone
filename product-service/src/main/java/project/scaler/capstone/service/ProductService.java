package project.scaler.capstone.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import project.scaler.capstone.dto.ProductDTOs.CreateProductRequest;
import project.scaler.capstone.dto.ProductDTOs.ProductResponse;
import project.scaler.capstone.dto.ProductDTOs.UpdateProductRequest;
import project.scaler.capstone.model.Category;
import project.scaler.capstone.model.Product;
import project.scaler.capstone.model.ProductDocument;
import project.scaler.capstone.repository.es.ProductSearchRepository;
import project.scaler.capstone.repository.jpa.CategoryRepository;
import project.scaler.capstone.repository.jpa.ProductRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductSearchRepository productSearchRepository;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository,
                          ProductSearchRepository productSearchRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.productSearchRepository = productSearchRepository;
    }

    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<ProductResponse> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public ProductResponse getProductDetails(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return mapToDTO(product);
    }

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Product product = new Product();
        product.setName(request.name());
        product.setDescription(request.description());
        product.setSpecifications(request.specifications());
        product.setImageUrl(request.imageUrl());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setCategory(category);

        Product saved = productRepository.save(product);
        productSearchRepository.save(toDocument(saved));
        return mapToDTO(saved);
    }

    @Transactional
    public ProductResponse updateProduct(Long productId, UpdateProductRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        product.setName(request.name());
        product.setDescription(request.description());
        product.setSpecifications(request.specifications());
        product.setImageUrl(request.imageUrl());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setCategory(category);

        Product updated = productRepository.save(product);
        productSearchRepository.save(toDocument(updated));
        return mapToDTO(updated);
    }

    public List<ProductResponse> searchProducts(String keyword) {
        return productSearchRepository
                .findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword)
                .stream()
                .map(this::mapDocumentToDTO)
                .collect(Collectors.toList());
    }

    public ProductDocument toDocument(Product product) {
        ProductDocument doc = new ProductDocument();
        doc.setId(String.valueOf(product.getId()));
        doc.setName(product.getName());
        doc.setDescription(product.getDescription());
        doc.setSpecifications(product.getSpecifications());
        doc.setImageUrl(product.getImageUrl());
        doc.setPrice(product.getPrice());
        doc.setCategoryName(product.getCategory() != null ? product.getCategory().getName() : null);
        return doc;
    }

    private ProductResponse mapToDTO(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getSpecifications(),
                product.getImageUrl(),
                product.getPrice(),
                product.getCategory() != null ? product.getCategory().getName() : null
        );
    }

    private ProductResponse mapDocumentToDTO(ProductDocument doc) {
        Long id = doc.getId() != null ? Long.valueOf(doc.getId()) : null;
        return new ProductResponse(
                id,
                doc.getName(),
                doc.getDescription(),
                doc.getSpecifications(),
                doc.getImageUrl(),
                doc.getPrice(),
                doc.getCategoryName()
        );
    }
}