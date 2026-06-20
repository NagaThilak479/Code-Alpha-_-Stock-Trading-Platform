package com.trading.simulator;

import java.text.NumberFormat;
import java.util.Locale;

/** Centralizes Indian-rupee currency formatting for a consistent UI. */
public final class Money {
    private Money() { }
    public static String format(double value) { return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN")).format(value); }
}
