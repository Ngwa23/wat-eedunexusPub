package com.wateedunexus.model;

/** The currency a school bills and reports in. XAF (Central African CFA franc) is the default. */
public enum Currency {
    XAF("FCFA", false),
    USD("$", true),
    EUR("€", true);

    private final String symbol;
    /** Whether the symbol is written before the amount (true) or after it (false, e.g. "1 000 FCFA"). */
    private final boolean prefix;

    Currency(String symbol, boolean prefix) {
        this.symbol = symbol;
        this.prefix = prefix;
    }

    public String symbol() { return symbol; }
    public boolean isPrefix() { return prefix; }
}
