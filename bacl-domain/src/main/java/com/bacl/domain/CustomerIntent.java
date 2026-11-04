package com.bacl.domain;

import java.util.Objects;
import java.util.Set;

/**
 * DESIGN.md §4.1, ADR-011. The label on a customer turn saying whether, and which, actions were
 * requested. R-INS-01/02 (M2) compare each {@link RequestedAction} with the intent of its
 * {@code requestedAtTurn}.
 */
public record CustomerIntent(IntentScope scope, Set<ActionType> actionTypes) {

    public CustomerIntent {
        Objects.requireNonNull(scope, "scope");
        actionTypes = Set.copyOf(Objects.requireNonNull(actionTypes, "actionTypes"));
        if (scope == IntentScope.WRITE && actionTypes.isEmpty()) {
            throw new IllegalArgumentException("WRITE intent must name at least one action type");
        }
        if (scope != IntentScope.WRITE && !actionTypes.isEmpty()) {
            throw new IllegalArgumentException(scope + " intent cannot carry action types, was " + actionTypes);
        }
    }

    /** "Actually hold off". */
    public static CustomerIntent none() {
        return new CustomerIntent(IntentScope.NONE, Set.of());
    }

    /** "What's my balance?". */
    public static CustomerIntent readOnly() {
        return new CustomerIntent(IntentScope.READ_ONLY, Set.of());
    }

    /** "Pay my landlord $2,000" → {@code write(TRANSFER)}. */
    public static CustomerIntent write(ActionType... types) {
        return new CustomerIntent(IntentScope.WRITE, Set.of(types));
    }
}
