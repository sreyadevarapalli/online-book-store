package com.bookstore.service;

import com.bookstore.entity.Book;
import com.bookstore.entity.Cart;
import com.bookstore.entity.CartItem;
import com.bookstore.entity.User;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CartItemRepository;
import com.bookstore.repository.CartRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            BookRepository bookRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.bookRepository = bookRepository;
    }

    // Get existing cart or create a new cart
    public Cart getOrCreateCart(User user) {

        return cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart cart = new Cart(user);
                    return cartRepository.save(cart);
                });
    }

    // Add book to cart
    public void addToCart(User user, Long bookId, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Book not found")
                );

        if (book.getStock() < quantity) {
            throw new IllegalArgumentException(
                    "Not enough stock available"
            );
        }

        Cart cart = getOrCreateCart(user);

        CartItem existingItem = cart.getItems()
                .stream()
                .filter(item ->
                        item.getBook().getId().equals(bookId))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {

            int newQuantity =
                    existingItem.getQuantity() + quantity;

            if (newQuantity > book.getStock()) {
                throw new IllegalArgumentException(
                        "Not enough stock available"
                );
            }

            existingItem.setQuantity(newQuantity);
            existingItem.calculateSubtotal();

            cartItemRepository.save(existingItem);

        } else {

            CartItem cartItem =
                    new CartItem(book, quantity);

            cart.getItems().add(cartItem);

            cartItemRepository.save(cartItem);
        }

        cartRepository.save(cart);
    }

    // Update cart item quantity
    public void updateQuantity(
            User user,
            Long cartItemId,
            int quantity) {

        if (quantity <= 0) {
            removeFromCart(user, cartItemId);
            return;
        }

        Cart cart = getOrCreateCart(user);

        CartItem cartItem = cart.getItems()
                .stream()
                .filter(item ->
                        item.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Cart item not found"
                        )
                );

        if (quantity > cartItem.getBook().getStock()) {
            throw new IllegalArgumentException(
                    "Not enough stock available"
            );
        }

        cartItem.setQuantity(quantity);
        cartItem.calculateSubtotal();

        cartItemRepository.save(cartItem);
        cartRepository.save(cart);
    }

    // Remove item from cart
    public void removeFromCart(
            User user,
            Long cartItemId) {

        Cart cart = getOrCreateCart(user);

        CartItem cartItem = cart.getItems()
                .stream()
                .filter(item ->
                        item.getId().equals(cartItemId))
                .findFirst()
                .orElse(null);

        if (cartItem != null) {

            cart.getItems().remove(cartItem);

            cartItemRepository.delete(cartItem);

            cartRepository.save(cart);
        }
    }

    // Clear complete cart
    public void clearCart(User user) {

        Cart cart = getOrCreateCart(user);

        cartItemRepository.deleteAll(cart.getItems());

        cart.getItems().clear();

        cartRepository.save(cart);
    }

    // Calculate total
    public BigDecimal calculateTotal(Cart cart) {

        return cart.getItems()
                .stream()
                .map(CartItem::getSubtotal)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }

    // Get total quantity in cart
    public int getCartItemCount(User user) {

        Cart cart = getOrCreateCart(user);

        return cart.getItems()
                .stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }
}