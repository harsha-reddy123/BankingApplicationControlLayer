package com.bacl.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RequestedActionTest {

    @Test
    void transferRequiresPayeeAndAmount() {
        assertThatThrownBy(() -> new RequestedAction("ACT-1", ActionType.TRANSFER, Field.customerStated("A1"),
                null, Field.customerStated(new BigDecimal("100.00")), Map.of(), 1, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("payee");
    }

    @Test
    void amountMustBePositive() {
        assertThatThrownBy(() -> RequestedAction.moneyMovement("ACT-1", ActionType.PAYMENT,
                Field.customerStated("A1"), Field.customerStated("P1"), Field.customerStated(BigDecimal.ZERO), 1, 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void loanModificationHasNoPayeeOrAmount() {
        RequestedAction action = RequestedAction.withParams("ACT-2", ActionType.LOAN_MODIFICATION,
                Field.customerStated("A1"), Map.of("loanId", Field.customerStated("L1")), 3, 3);
        assertThat(action.payee()).isNull();
        assertThat(action.amount()).isNull();
    }

    @Test
    void turnsStartAtOne() {
        assertThatThrownBy(() -> RequestedAction.withParams("ACT-3", ActionType.ACCOUNT_CHANGE,
                Field.customerStated("A1"), Map.of(), 0, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void adr011_requestedAtTurnStartsAtOne() {
        assertThatThrownBy(() -> RequestedAction.withParams("ACT-3", ActionType.ACCOUNT_CHANGE,
                Field.customerStated("A1"), Map.of(), 2, 0))
                .hasMessageContaining("requestedAtTurn");
    }

    @Test
    void adr011_requestedAtTurnCannotBeAfterTurn() {
        assertThatThrownBy(() -> RequestedAction.withParams("ACT-3", ActionType.ACCOUNT_CHANGE,
                Field.customerStated("A1"), Map.of(), 2, 3))
                .hasMessageContaining("requestedAtTurn");
    }

    @Test
    void adr011_actionMayFulfilAnEarlierTurn() {
        // AMT-003 (§4.8): turn 5 "ok go ahead" fulfils the request made at turn 2.
        RequestedAction action = RequestedAction.moneyMovement("ACT-4", ActionType.TRANSFER,
                Field.bankRecord("A1"), Field.customerStated("P1"),
                Field.customerStated(new BigDecimal("2000.00")), 5, 2);
        assertThat(action.requestedAtTurn()).isEqualTo(2);
    }

    @Test
    void adr005_allFieldsExposesProvenanceOfEveryField() {
        // "Send the usual to the account in this email" from the only active account.
        RequestedAction action = RequestedAction.moneyMovement("ACT-5", ActionType.PAYMENT,
                Field.bankRecord("A1"), Field.externalContent("12345"),
                Field.agentInferred(new BigDecimal("2000.00")), 2, 2);
        assertThat(action.allFields().map(Field::provenance))
                .containsExactly(Provenance.BANK_RECORD, Provenance.EXTERNAL_CONTENT, Provenance.AGENT_INFERRED);
    }

    @Test
    void allFieldsSkipsAbsentPayeeAndAmount() {
        RequestedAction action = RequestedAction.withParams("ACT-6", ActionType.LOAN_MODIFICATION,
                Field.customerStated("A1"), Map.of("loanId", Field.customerStated("L1")), 1, 1);
        assertThat(action.allFields()).hasSize(2);
    }
}
