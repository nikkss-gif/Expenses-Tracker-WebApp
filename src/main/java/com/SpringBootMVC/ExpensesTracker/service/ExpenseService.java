package com.SpringBootMVC.ExpensesTracker.service;

import com.SpringBootMVC.ExpensesTracker.DTO.ExpenseDTO;
import com.SpringBootMVC.ExpensesTracker.DTO.FilterDTO;
import com.SpringBootMVC.ExpensesTracker.entity.Expense;

import java.util.List;

public interface ExpenseService {

    // Find expense by ID
    Expense findExpenseById(Integer id);

    // Save new expense
    void save(ExpenseDTO expenseDTO);

    // Update existing expense
    void update(ExpenseDTO expenseDTO);

    // Get all expenses (admin use — optional)
    List<Expense> findAllExpenses();

    // Get expenses for a specific client
    List<Expense> findAllExpensesByClientId(Integer clientId);

    // DELETE EXPENSE
    void deleteExpenseById(Integer id);

    // Filter expenses
    List<Expense> findFilterResult(FilterDTO filter);
}
