package com.library.management.controller;

import com.library.management.model.Book;
import com.library.management.service.BookService;
import com.library.management.service.CategoryService;
import com.library.management.service.LibraryBranchService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;
    private final CategoryService categoryService;
    private final LibraryBranchService branchService;

    @Autowired
    public BookController(BookService bookService,
                          CategoryService categoryService,
                          LibraryBranchService branchService) {
        this.bookService = bookService;
        this.categoryService = categoryService;
        this.branchService = branchService;
    }

    @GetMapping
    public String listBooks(@RequestParam(value = "search", required = false) String search,
                            @RequestParam(value = "category", required = false) Long categoryId,
                            Model model) {
        List<Book> books;
        if (categoryId != null) {
            books = bookService.getBooksByCategory(categoryId);
        } else if (search != null && !search.trim().isEmpty()) {
            books = bookService.searchBooks(search);
        } else {
            books = bookService.getAllBooks();
        }

        model.addAttribute("books", books);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("branches", branchService.getAllBranches());
        model.addAttribute("searchQuery", search);
        model.addAttribute("selectedCategory", categoryId);
        model.addAttribute("newBook", new Book());
        model.addAttribute("activePage", "books");
        return "books";
    }

    @PostMapping("/save")
    public String saveBook(@Valid @ModelAttribute("newBook") Book book,
                           BindingResult result,
                           @RequestParam(value = "categoryId", required = false) Long categoryId,
                           @RequestParam(value = "branchId", required = false) Long branchId,
                           RedirectAttributes redirectAttributes,
                           Model model) {
        if (categoryId != null) {
            categoryService.getCategoryById(categoryId).ifPresent(book::setCategory);
        }
        if (branchId != null) {
            branchService.getBranchById(branchId).ifPresent(book::setBranch);
        }

        if (result.hasErrors()) {
            model.addAttribute("books", bookService.getAllBooks());
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("branches", branchService.getAllBranches());
            model.addAttribute("activePage", "books");
            model.addAttribute("showAddModal", true);
            return "books";
        }

        bookService.saveBook(book);
        redirectAttributes.addFlashAttribute("successMessage", "Book saved successfully!");
        return "redirect:/books";
    }

    @PostMapping("/delete/{id}")
    public String deleteBook(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            bookService.deleteBook(id);
            redirectAttributes.addFlashAttribute("successMessage", "Book deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cannot delete book as it may be currently borrowed.");
        }
        return "redirect:/books";
    }
}
