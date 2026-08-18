package com.bookstore.repository;

import com.bookstore.entity.CartItem;
import com.bookstore.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByBook(Book book);
}