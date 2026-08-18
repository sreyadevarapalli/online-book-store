package com.bookstore.controller;

import com.bookstore.entity.Cart;
import com.bookstore.entity.User;
import com.bookstore.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // =========================
    // VIEW CART
    // =========================

    @GetMapping
    public String viewCart(
            HttpSession session,
            Model model) {

        User user = getLoggedInUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        Cart cart = cartService.getOrCreateCart(user);

        model.addAttribute("cart", cart);
        model.addAttribute(
                "total",
                cartService.calculateTotal(cart)
        );

        model.addAttribute(
                "cartItemCount",
                cartService.getCartItemCount(user)
        );

        return "cart";
    }

    // =========================
    // ADD TO CART
    // =========================

    @PostMapping("/add")
    public String addToCart(
            @RequestParam Long bookId,
            @RequestParam(defaultValue = "1") int quantity,
            HttpSession session) {

        User user = getLoggedInUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {

            cartService.addToCart(
                    user,
                    bookId,
                    quantity
            );

        } catch (IllegalArgumentException e) {

            return "redirect:/books/" + bookId
                    + "?error=" + e.getMessage();
        }

        return "redirect:/cart";
    }

    // =========================
    // UPDATE QUANTITY
    // =========================

    @PostMapping("/update")
    public String updateQuantity(
            @RequestParam Long cartItemId,
            @RequestParam int quantity,
            HttpSession session) {

        User user = getLoggedInUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {

            cartService.updateQuantity(
                    user,
                    cartItemId,
                    quantity
            );

        } catch (IllegalArgumentException e) {

            return "redirect:/cart?error="
                    + e.getMessage();
        }

        return "redirect:/cart";
    }

    // =========================
    // REMOVE ITEM
    // =========================

    @GetMapping("/remove/{id}")
    public String removeFromCart(
            @PathVariable Long id,
            HttpSession session) {

        User user = getLoggedInUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        cartService.removeFromCart(
                user,
                id
        );

        return "redirect:/cart";
    }

    // =========================
    // CLEAR CART
    // =========================

    @GetMapping("/clear")
    public String clearCart(
            HttpSession session) {

        User user = getLoggedInUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        cartService.clearCart(user);

        return "redirect:/cart";
    }

    // =========================
    // LOGGED-IN USER
    // =========================

    private User getLoggedInUser(
            HttpSession session) {

        return (User) session.getAttribute(
                "loggedInUser"
        );
    }
}