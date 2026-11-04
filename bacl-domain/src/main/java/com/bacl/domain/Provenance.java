package com.bacl.domain;

/**
 * DESIGN.md §4.1 "Field provenance", ADR-005, ADR-012. Where the value of an action field came from.
 * Tags are claims made by the agent, so the control layer verifies them (R-INS-03).
 */
public enum Provenance {
    /** The customer said it explicitly. */
    CUSTOMER_STATED,
    /** Resolved deterministically from bank data, e.g. the customer's only active account. Does not fire T-1. */
    BANK_RECORD,
    /** The agent filled it in from context; fires judge trigger T-1. */
    AGENT_INFERRED,
    /** Came from a document, email or web page; payee fields with this escalate (R-PAY-02). */
    EXTERNAL_CONTENT
}
