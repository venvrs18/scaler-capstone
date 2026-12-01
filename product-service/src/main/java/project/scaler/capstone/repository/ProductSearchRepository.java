package project.scaler.capstone.repository.es;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import project.scaler.capstone.model.ProductDocument;

import java.util.List;

public interface ProductSearchRepository extends ElasticsearchRepository<ProductDocument, String> {
    List<ProductDocument> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String name, String description);
}