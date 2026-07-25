package com.wateedunexus.controller;

import com.wateedunexus.model.Expense;
import com.wateedunexus.repository.ExpenseRepository;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController extends AbstractCrudController<Expense> {
    public ExpenseController(ExpenseRepository repository) {
        super(repository);
    }
}
