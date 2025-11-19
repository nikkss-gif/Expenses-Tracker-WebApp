package com.SpringBootMVC.ExpensesTracker.controller;

import com.SpringBootMVC.ExpensesTracker.DTO.ExpenseDTO;
import com.SpringBootMVC.ExpensesTracker.service.CategoryService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ExpenseController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/showAdd")
    public String showAddPage(Model model, HttpSession session) {

        // Client check
        if (session.getAttribute("client") == null) {
            return "redirect:/login";
        }

        // DEBUG PRINT
        System.out.println("Categories Found: " + categoryService.findAllCategories());

        model.addAttribute("expense", new ExpenseDTO());
        model.addAttribute("categories", categoryService.findAllCategories());

        // 🚨 EXACT HTML FILE NAME
        return "add-expense";   // ← must match exact .html file name
    }
}
