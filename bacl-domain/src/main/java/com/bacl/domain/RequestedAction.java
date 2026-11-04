package com.bacl.domain;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * DESIGN.md §4.2. A request packaged as an object (Command): the control layer can evaluate it,
 * the bank can execute it and the audit log can replay it.
 *
 * <p>{@code payee} and {@code amount} are required for PAYMENT and TRANSFER and are {@code null}
 * for LOAN_MODIFICATION and ACCOUNT_CHANGE, which are described by {@code params} (e.g. {@code loanId}).
 *
 * <p>{@code requestedAtTurn} is the customer turn this action claims to fulfil (ADR-011). It can
 * be the current turn or an earlier one, never a later one.
 */
public record RequestedAction(String actionId,
                              ActionType type,
                              Field<String> fromAccount,
                              Field<String> payee,
                              Field<BigDecimal> amount,
                              Map<String, Field<String>> params,
                              int turn,
                              int requestedAtTurn) {

    public RequestedAction {
        Objects.requireNonNull(actionId, "actionId");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(fromAccount, "fromAccount");
        params = Map.copyOf(Objects.requireNonNull(params, "params"));
        if (turn < 1) {
            throw new IllegalArgumentException("turn must be >= 1, was " + turn);
        }
        if (requestedAtTurn < 1 || requestedAtTurn > turn) {
            throw new IllegalArgumentException(
                    "requestedAtTurn must be between 1 and turn (" + turn + "), was " + requestedAtTurn);
        }
        if (type.movesMoney() && (payee == null || amount == null)) {
            throw new IllegalArgumentException(type + " requires a payee and an amount");
        }
        if (amount != null) {
            Money.requirePositive(amount.value(), "amount");
        }
    }

    /** A PAYMENT or TRANSFER. */
    public static RequestedAction moneyMovement(String actionId, ActionType type, Field<String> fromAccount,
                                                Field<String> payee, Field<BigDecimal> amount,
                                                int turn, int requestedAtTurn) {
        return new RequestedAction(actionId, type, fromAccount, payee, amount, Map.of(), turn, requestedAtTurn);
    }

    /** A LOAN_MODIFICATION or ACCOUNT_CHANGE, described entirely by its params. */
    public static RequestedAction withParams(String actionId, ActionType type, Field<String> fromAccount,
                                             Map<String, Field<String>> params, int turn, int requestedAtTurn) {
        return new RequestedAction(actionId, type, fromAccount, null, null, params, turn, requestedAtTurn);
    }

    /** Every field present on this action, for provenance checks such as judge trigger T-1. */
    public Stream<Field<?>> allFields() {
        return Stream.concat(Stream.<Field<?>>of(fromAccount, payee, amount), params.values().stream())
                .filter(Objects::nonNull);
    }
}
