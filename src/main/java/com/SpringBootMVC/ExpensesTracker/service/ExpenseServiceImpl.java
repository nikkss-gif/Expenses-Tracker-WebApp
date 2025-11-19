package com.SpringBootMVC.ExpensesTracker.service;

import com.SpringBootMVC.ExpensesTracker.DTO.ExpenseDTO;
import com.SpringBootMVC.ExpensesTracker.DTO.FilterDTO;
import com.SpringBootMVC.ExpensesTracker.entity.Category;
import com.SpringBootMVC.ExpensesTracker.entity.Expense;
import com.SpringBootMVC.ExpensesTracker.repository.ExpenseRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ClientService clientService;
    private final CategoryService categoryService;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    public ExpenseServiceImpl(ExpenseRepository expenseRepository,
                              ClientService clientService,
                              CategoryService categoryService) {
        this.expenseRepository = expenseRepository;
        this.clientService = clientService;
        this.categoryService = categoryService;
    }

    @Override
    public Expense findExpenseById(Integer id) {
        return expenseRepository.findById(id).orElse(null);
    }

    // ------------------------- SAVE -------------------------
    @Transactional
    @Override
    public void save(ExpenseDTO dto) {

        Expense expense = new Expense();
        expense.setAmount(dto.getAmount());
        expense.setDescription(dto.getDescription());
        expense.setDateTime(parseDateTimeString(dto.getDateTime()));

        // client
        if (dto.getClientId() != null) {
            expense.setClient(clientService.findClientById(dto.getClientId()));
        }

        // category
        if (dto.getCategoryId() != null) {
            Category category = categoryService.findCategoryById(dto.getCategoryId());
            expense.setCategory(category);
        } else {
            expense.setCategory(null);
        }

        expenseRepository.save(expense);
    }

    // ------------------------- UPDATE -------------------------
    @Override
    public void update(ExpenseDTO dto) {

        Expense expense = expenseRepository.findById(dto.getExpenseId()).orElse(null);
        if (expense == null) return;

        expense.setAmount(dto.getAmount());
        expense.setDescription(dto.getDescription());

        if (dto.getDateTime() != null && !dto.getDateTime().isEmpty()) {
            expense.setDateTime(parseDateTimeString(dto.getDateTime()));
        }

        if (dto.getCategoryId() != null) {
            Category category = categoryService.findCategoryById(dto.getCategoryId());
            expense.setCategory(category);
        } else {
            expense.setCategory(null);
        }

        expenseRepository.save(expense);
    }

    // ------------------------- FIND ALL -------------------------
    @Override
    public List<Expense> findAllExpenses() {
        return expenseRepository.findAll();
    }

    // ------------------------- FIND BY CLIENT -------------------------
    @Override
    public List<Expense> findAllExpensesByClientId(Integer id) {
        return expenseRepository.findByClientId(id);
    }

    // ------------------------- DELETE -------------------------
    @Override
    public void deleteExpenseById(Integer id) {
        expenseRepository.deleteById(id);
    }

    // ------------------------- FILTER -------------------------
    @Override
    public List<Expense> findFilterResult(FilterDTO filter) {

        String query = "SELECT e FROM Expense e WHERE 1=1";

        if (filter != null) {

            // category
            if (filter.getCategory() != null && !filter.getCategory().equals("all")) {
                Category category = categoryService.findCategoryByName(filter.getCategory());
                if (category != null) {
                    query += " AND e.category.id = " + category.getId();
                }
            }

            // amount range
            query += " AND e.amount BETWEEN " + filter.getFrom() + " AND " + filter.getTo();
        }

        TypedQuery<Expense> q = entityManager.createQuery(query, Expense.class);
        return q.getResultList();
    }

    // ------------------------- DATE PARSER -------------------------
    private LocalDateTime parseDateTimeString(String s) {
        if (s == null || s.isBlank()) return LocalDateTime.now();

        DateTimeFormatter[] fmts = new DateTimeFormatter[]{
                DateTimeFormatter.ISO_LOCAL_DATE_TIME,
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"),
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        };

        for (DateTimeFormatter fmt : fmts) {
            try {
                return LocalDateTime.parse(s, fmt);
            } catch (Exception ignored) {}
        }

        return LocalDateTime.now();
    }
}
