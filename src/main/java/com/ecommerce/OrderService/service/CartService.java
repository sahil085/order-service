package com.ecommerce.OrderService.service;

import com.ecommerce.OrderService.client.InventoryClient;
import com.ecommerce.OrderService.dto.CartRequest;
import com.ecommerce.OrderService.dto.CartResponse;
import com.ecommerce.OrderService.dto.UpdateCartItemRequest;
import com.ecommerce.OrderService.entity.Cart;
import com.ecommerce.OrderService.entity.CartItem;
import com.ecommerce.OrderService.exception.CartNotFoundException;
import com.ecommerce.OrderService.exception.UnauthorizedActionException;
import com.ecommerce.OrderService.repository.CartRepository;
import com.ecommerce.OrderService.util.UserContext;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CartService {

    private final CartRepository cartRepo;
    private final InventoryClient inventoryClient;

    // 🔥 Add multiple items
    public CartResponse addItems(CartRequest request) {

        validateRole();

        String user = UserContext.getUser();
        log.info("Adding items to cart for user={}", user);

        Cart cart = cartRepo.findByUserEmail(user)
                .orElseGet(() -> createCart(user));

        for (CartRequest.Item item : request.getItems()) {

            Optional<CartItem> existing = cart.getItems().stream()
                    .filter(i -> i.getProductId().equals(item.getProductId()))
                    .findFirst();
            int requestedQuantity = item.getQuantity() + existing.map(CartItem::getQuantity).orElse(0);
            inventoryClient.validateAvailability(item.getProductId(), requestedQuantity);

            if (existing.isPresent()) {
                log.info("Updating quantity for productId={}", item.getProductId());

                existing.get().setQuantity(
                        existing.get().getQuantity() + item.getQuantity()
                );

            } else {
                log.info("Adding new productId={} to cart", item.getProductId());

                CartItem newItem = CartItem.builder()
                        .productId(item.getProductId())
                        .quantity(item.getQuantity())
                        .cart(cart)
                        .build();

                cart.getItems().add(newItem);
            }
        }

        cartRepo.save(cart);

        log.info("Cart updated successfully for user={}", user);

        return map(cart);
    }

    // 🔥 Replace full cart
    public CartResponse replaceCart(CartRequest request) {

        validateRole();

        String user = UserContext.getUser();
        log.info("Replacing cart for user={}", user);

        Cart cart = cartRepo.findByUserEmail(user)
                .orElseGet(() -> createCart(user));

        cart.getItems().clear();

        for (CartRequest.Item item : request.getItems()) {
            inventoryClient.validateAvailability(item.getProductId(), item.getQuantity());

            CartItem newItem = CartItem.builder()
                    .productId(item.getProductId())
                    .quantity(item.getQuantity())
                    .cart(cart)
                    .build();

            cart.getItems().add(newItem);
        }

        cartRepo.save(cart);

        log.info("Cart replaced successfully for user={}", user);

        return map(cart);
    }

    // 🔥 Update quantity
    public CartResponse updateItem(UpdateCartItemRequest req) {

        validateRole();

        String user = UserContext.getUser();
        log.info("Updating cart item for user={}, productId={}", user, req.getProductId());

        Cart cart = getCartEntity(user);

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(req.getProductId()))
                .findFirst()
                .orElseThrow(() -> new CartNotFoundException("Item not found in cart"));

        inventoryClient.validateAvailability(req.getProductId(), req.getQuantity());

        item.setQuantity(req.getQuantity());

        cartRepo.save(cart);

        return map(cart);
    }

    // 🔥 Remove item
    public CartResponse removeItem(Long productId) {

        validateRole();

        String user = UserContext.getUser();
        log.info("Removing productId={} from cart for user={}", productId, user);

        Cart cart = getCartEntity(user);

        boolean removed = cart.getItems().removeIf(i -> i.getProductId().equals(productId));

        if (!removed) {
            throw new CartNotFoundException("Item not found in cart");
        }

        cartRepo.save(cart);

        return map(cart);
    }

    public CartResponse getCart() {

        validateRole();

        String user = UserContext.getUser();
        log.info("Fetching cart for user={}", user);

        return map(getCartEntity(user));
    }

    // 🔧 helpers

    private Cart getCartEntity(String user) {
        return cartRepo.findByUserEmail(user)
                .orElseThrow(() -> new CartNotFoundException("Cart not found"));
    }

    private Cart createCart(String user) {
        log.info("Creating new cart for user={}", user);

        return cartRepo.save(
                Cart.builder()
                        .userEmail(user)
                        .items(new ArrayList<>())
                        .build()
        );
    }

    private void validateRole() {
        if (!"ROLE_CUSTOMER".equals(UserContext.getRole())) {
            log.error("Unauthorized role access: {}", UserContext.getRole());
            throw new UnauthorizedActionException("Only customers can manage cart");
        }
    }

    private CartResponse map(Cart cart) {
        return CartResponse.builder()
                .cartId(cart.getId())
                .user(cart.getUserEmail())
                .items(cart.getItems().stream()
                        .map(i -> CartResponse.Item.builder()
                                .productId(i.getProductId())
                                .quantity(i.getQuantity())
                                .build())
                        .toList())
                .build();
    }
}
