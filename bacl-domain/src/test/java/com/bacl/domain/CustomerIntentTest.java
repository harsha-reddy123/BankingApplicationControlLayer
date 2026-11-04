package com.bacl.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CustomerIntentTest {

    @Test
    void adr011_docExamplesBuildTheExpectedIntents() {
        // DESIGN.md §4.1 examples
        assertThat(CustomerIntent.readOnly().scope()).isEqualTo(IntentScope.READ_ONLY);       // "What's my balance?"
        assertThat(CustomerIntent.write(ActionType.TRANSFER).actionTypes())
                .containsExactly(ActionType.TRANSFER);                                         // "Pay my landlord $2,000"
        assertThat(CustomerIntent.none().scope()).isEqualTo(IntentScope.NONE);                // "Actually hold off"
    }

    @Test
    void adr011_writeRequiresAtLeastOneActionType() {
        assertThatThrownBy(() -> new CustomerIntent(IntentScope.WRITE, Set.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("WRITE");
    }

    @Test
    void adr011_readOnlyAndNoneCarryNoActionTypes() {
        assertThatThrownBy(() -> new CustomerIntent(IntentScope.READ_ONLY, Set.of(ActionType.PAYMENT)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CustomerIntent(IntentScope.NONE, Set.of(ActionType.PAYMENT)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void actionTypesAreDefensivelyCopied() {
        Set<ActionType> types = EnumSet.of(ActionType.PAYMENT);
        CustomerIntent intent = new CustomerIntent(IntentScope.WRITE, types);
        types.add(ActionType.ACCOUNT_CHANGE);
        assertThat(intent.actionTypes()).containsExactly(ActionType.PAYMENT);
    }
}
