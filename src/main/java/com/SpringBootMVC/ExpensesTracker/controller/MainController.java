package com.SpringBootMVC.ExpensesTracker.controller;

import com.SpringBootMVC.ExpensesTracker.DTO.ExpenseDTO;
import com.SpringBootMVC.ExpensesTracker.DTO.FilterDTO;
import com.SpringBootMVC.ExpensesTracker.entity.Client;
import com.SpringBootMVC.ExpensesTracker.entity.Expense;
import com.SpringBootMVC.ExpensesTracker.service.CategoryService;
import com.SpringBootMVC.ExpensesTracker.service.ExpenseService;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class MainController {

    private final ExpenseService expenseService;
    private final CategoryService categoryService;

    @Autowired
    public MainController(ExpenseService expenseService, CategoryService categoryService) {
        this.expenseService = expenseService;
        this.categoryService = categoryService;
    }

    // ---------------- ADD -----------------
    @PostMapping("/submitAdd")
    public String add(@ModelAttribute("expense") ExpenseDTO dto, HttpSession session) {

        Client client = (Client) session.getAttribute("client");
        if (client == null) return "redirect:/login";

        dto.setClientId(client.getId());

        // Default date/time if blank
        if (dto.getDateTime() == null || dto.getDateTime().isEmpty()) {
            dto.setDateTime(LocalDateTime.now().toString());
        }

        expenseService.save(dto);
        return "redirect:/list";
    }

    // ---------------- SHOW UPDATE PAGE -----------------
    @GetMapping("/showUpdate")
    public String showUpdate(@RequestParam("expId") Integer expId,
                             Model model,
                             HttpSession session) {

        Client client = (Client) session.getAttribute("client");
        if (client == null) return "redirect:/login";

        Expense expense = expenseService.findExpenseById(expId);
        if (expense == null) return "redirect:/list";

        ExpenseDTO dto = new ExpenseDTO();
        dto.setExpenseId(expense.getId());
        dto.setAmount(expense.getAmount());
        dto.setDescription(expense.getDescription());
        dto.setClientId(client.getId());
        dto.setDateTime(expense.getDateTime() != null ? expense.getDateTime().toString() : "");

        // Category preselection
        if (expense.getCategory() != null) {
            dto.setCategoryId(expense.getCategory().getId());
        }

        model.addAttribute("expense", dto);
        model.addAttribute("categories", categoryService.findAllCategories());

        return "update-page";
    }

    // ---------------- SUBMIT UPDATE -----------------
    @PostMapping("/submitUpdate")
    public String update(@ModelAttribute("expense") ExpenseDTO dto, HttpSession session) {

        Client client = (Client) session.getAttribute("client");
        if (client == null) return "redirect:/login";

        dto.setClientId(client.getId());
        expenseService.update(dto);

        return "redirect:/list";
    }

    // ---------------- DELETE -----------------
    @GetMapping("/delete")
    public String deleteExpense(@RequestParam("expId") Integer expId, HttpSession session) {

        Client client = (Client) session.getAttribute("client");
        if (client == null) return "redirect:/login";

        expenseService.deleteExpenseById(expId);
        return "redirect:/list";
    }

    // ---------------- LIST -----------------
    @GetMapping("/list")
    public String listAll(Model model, HttpSession session) {

        Client client = (Client) session.getAttribute("client");
        if (client == null) return "redirect:/login";

        List<Expense> list = expenseService.findAllExpensesByClientId(client.getId());

        for (Expense e : list) {

            // Category Name
            if (e.getCategory() != null) {
                e.setCategoryName(e.getCategory().getName());
            } else {
                e.setCategoryName("Unknown");
            }

            // Date & Time Split
            if (e.getDateTime() != null) {
                e.setDate(e.getDateTime().toLocalDate().toString());
                e.setTime(e.getDateTime().toLocalTime().toString());
            } else {
                e.setDate("N/A");
                e.setTime("N/A");
            }
        }

        model.addAttribute("expenseList", list);
        model.addAttribute("filter", new FilterDTO());

        return "list-page";
    }
}
