package project.scaler.capstone.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import project.scaler.capstone.dto.CartDTOs.*;
import project.scaler.capstone.model.Cart;
import project.scaler.capstone.model.CartItem;
import project.scaler.capstone.repository.CartRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CartService {

    private final CartRepository cartRepository;

    public CartService(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    @CacheEvict(value = "carts", key = "#userId")
    public CartResponse addToCart(Long userId, AddToCartRequest request) {
        Cart cart = cartRepository.findByUserId(userId).orElseGet(() -> {
            Cart newCart = new Cart();
            newCart.setUserId(userId);
            return newCart;
        });

        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(request.productId()))
                .findFirst();

        if (existingItem.isPresent()) {
            existingItem.get().setQuantity(existingItem.get().getQuantity() + request.quantity());
        } else {
            CartItem newItem = new CartItem();
            newItem.setProductId(request.productId());
            newItem.setProductName("Product #" + request.productId());
            newItem.setQuantity(request.quantity());
            newItem.setPriceAtAddition(BigDecimal.ZERO);
            cart.addItem(newItem);
        }

        cartRepository.save(cart);
        return buildCartResponse(cart);
    }

    @Cacheable(value = "carts", key = "#userId")
    public CartResponse getCartReview(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart is empty"));
        return buildCartResponse(cart);
    }

    @CacheEvict(value = "carts", key = "#userId")
    public CheckoutResponse checkout(Long userId, CheckoutRequest request) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("No active cart found"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        BigDecimal totalAmount = buildCartResponse(cart).cartTotal();
        String orderReference = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        cart.getItems().clear();
        cartRepository.save(cart);

        return new CheckoutResponse(
                "SUCCESS",
                orderReference,
                totalAmount,
                "Order placed successfully using " + request.paymentMethod() + " to " + request.deliveryAddress()
        );
    }

    private CartResponse buildCartResponse(Cart cart) {
        List<CartItemResponse> itemResponses = cart.getItems().stream().map(item -> {
            BigDecimal unitPrice = item.getPriceAtAddition() != null ? item.getPriceAtAddition() : BigDecimal.ZERO;
            return new CartItemResponse(
                    item.getProductId(),
                    item.getProductName(),
                    item.getQuantity(),
                    unitPrice,
                    unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()))
            );
        }).collect(Collectors.toList());

        BigDecimal total = itemResponses.stream()
                .map(CartItemResponse::totalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(cart.getId(), itemResponses, total);
    }
}