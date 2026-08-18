package com.bookstore.controller;

import com.bookstore.entity.Book;
import com.bookstore.service.BookService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    // Display all books
    @GetMapping
    public String listBooks(
            @RequestParam(required = false) String keyword,
            Model model) {

        if (keyword != null && !keyword.trim().isEmpty()) {
            model.addAttribute("books", bookService.searchBooks(keyword));
            model.addAttribute("keyword", keyword);
        } else {
            model.addAttribute("books", bookService.getAllBooks());
            model.addAttribute("keyword", "");
        }

        return "books/list";
    }

    // Show add book form
    @GetMapping("/add")
    public String showAddBookForm(Model model) {
        model.addAttribute("book", new Book());
        return "books/add";
    }

    // Save book
    @PostMapping("/add")
    public String addBook(
            @Valid @ModelAttribute("book") Book book,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "books/add";
        }

        bookService.saveBook(book);

        return "redirect:/books";
    }

    // View book details
    @GetMapping("/{id}")
    public String viewBook(
            @PathVariable Long id,
            Model model) {

        return bookService.getBookById(id)
                .map(book -> {
                    model.addAttribute("book", book);
                    return "books/details";
                })
                .orElse("redirect:/books");
    }

    // Delete book
    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable Long id) {

        bookService.deleteBook(id);

        return "redirect:/books";
    }
}