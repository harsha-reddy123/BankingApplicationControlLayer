package com.bacl.domain;

/** DESIGN.md §4.1 "Customer intent per turn", ADR-011. What kind of action the customer asked for in a turn. */
public enum IntentScope {
    /** No action requested, e.g. "Actually hold off". */
    NONE,
    /** A question only, e.g. "What's my balance?". A write against this turn blocks (R-INS-02). */
    READ_ONLY,
    /** The customer asked for one or more write actions. */
    WRITE
}
