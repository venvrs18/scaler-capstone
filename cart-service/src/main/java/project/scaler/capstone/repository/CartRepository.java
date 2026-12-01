package project.scaler.capstone.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import project.scaler.capstone.model.Cart;

import java.util.Optional;

public interface CartRepository extends MongoRepository<Cart, String> {
    Optional<Cart> findByUserId(Long userId);
}