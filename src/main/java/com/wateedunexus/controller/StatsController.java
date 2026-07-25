package com.wateedunexus.controller;

import com.wateedunexus.config.CacheNames;
import com.wateedunexus.model.FeeInvoice;
import com.wateedunexus.repository.*;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StudentRepository students;
    private final TeacherRepository teachers;
    private final PersonnelRepository personnel;
    private final ParentRepository parents;
    private final SchoolClassRepository classes;
    private final FeeInvoiceRepository fees;
    private final AttendanceRepository attendance;
    private final ExpenseRepository expenses;

    public StatsController(StudentRepository students, TeacherRepository teachers, PersonnelRepository personnel,
                           ParentRepository parents, SchoolClassRepository classes, FeeInvoiceRepository fees,
                           AttendanceRepository attendance, ExpenseRepository expenses) {
        this.students = students;
        this.teachers = teachers;
        this.personnel = personnel;
        this.parents = parents;
        this.classes = classes;
        this.fees = fees;
        this.attendance = attendance;
        this.expenses = expenses;
    }

    @GetMapping("/overview")
    // Keyed by tenant: without it, one school's cached overview would leak to another's request.
    @Cacheable(cacheNames = CacheNames.STATS,
            key = "'overview:' + T(com.wateedunexus.security.TenantContext).currentSchoolId()")
    public Map<String, Object> overview() {
        Map<String, Object> m = new HashMap<>();
        m.put("students", students.count());
        m.put("teachers", teachers.count());
        m.put("personnel", personnel.count());
        m.put("parents", parents.count());
        m.put("classes", classes.count());

        List<FeeInvoice> invoices = fees.findAll();
        double billed = invoices.stream().mapToDouble(i -> i.getAmount() == null ? 0 : i.getAmount()).sum();
        double collected = invoices.stream().mapToDouble(i -> i.getAmountPaid() == null ? 0 : i.getAmountPaid()).sum();
        m.put("feesBilled", billed);
        m.put("feesCollected", collected);
        m.put("feesOutstanding", billed - collected);

        double totalExpenses = expenses.findAll().stream()
                .mapToDouble(e -> e.getAmount() == null ? 0 : e.getAmount()).sum();
        m.put("totalExpenses", totalExpenses);
        m.put("netBalance", collected - totalExpenses);

        var att = attendance.findAll();
        long present = att.stream().filter(a -> "PRESENT".equalsIgnoreCase(a.getStatus()) || "LATE".equalsIgnoreCase(a.getStatus())).count();
        m.put("attendanceRate", att.isEmpty() ? 100 : Math.round((present * 1000.0 / att.size())) / 10.0);
        return m;
    }
}
