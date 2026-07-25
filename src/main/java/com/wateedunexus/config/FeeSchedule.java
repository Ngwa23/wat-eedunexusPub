package com.wateedunexus.config;

import java.util.List;

/**
 * The school's standard annual fee schedule — the single source of truth used by
 * the fee statement/invoice, the "provision fees" action and the demo seeder.
 *
 * Accounting: the three term tuition charges sum to the total tuition (2,500);
 * the registration fee (300) is a separate one-off charge, so the annual grand
 * total is 2,800.
 */
public final class FeeSchedule {

    public static final String ACADEMIC_YEAR = "2025/2026";

    public enum Category { REGISTRATION, TUITION }

    /** One scheduled charge. {@code term} is also the key used to match existing FeeInvoice rows. */
    public record Line(String label, String term, double amount, Category category) {}

    /** Ordered as they should appear on the statement. The term is the matching key
        ("1st Installment", …); the label ("Installment 1") is the display/description text,
        kept distinct so a school can rename the term without every invoice's wording changing. */
    public static final List<Line> LINES = List.of(
            new Line("Registration Fee", "Registration",     300.0,  Category.REGISTRATION),
            new Line("Installment 1",    "1st Installment", 1200.0, Category.TUITION),
            new Line("Installment 2",    "2nd Installment",  800.0, Category.TUITION),
            new Line("Installment 3",    "3rd Installment",  500.0, Category.TUITION)
    );

    public static double tuitionTotal() {
        return LINES.stream().filter(l -> l.category() == Category.TUITION).mapToDouble(Line::amount).sum();
    }

    public static double registrationTotal() {
        return LINES.stream().filter(l -> l.category() == Category.REGISTRATION).mapToDouble(Line::amount).sum();
    }

    public static double grandTotal() {
        return LINES.stream().mapToDouble(Line::amount).sum();
    }

    /** Normalise a fee row's term/description to a schedule term key ("Registration", "Term 1", …). */
    public static String normaliseTerm(String term, String description) {
        String t = term == null ? "" : term.trim();
        for (Line l : LINES) {
            if (l.term().equalsIgnoreCase(t)) return l.term();
        }
        String d = description == null ? "" : description.toLowerCase();
        if (d.contains("registration")) return "Registration";
        return t.isEmpty() ? "Other" : t;
    }

    private FeeSchedule() {}
}
