package com.bacl.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PayeeTest {

    @Test
    void aliasesAreDefensivelyCopied() {
        List<String> aliases = new ArrayList<>(List.of("landlord"));
        Payee payee = new Payee("P1", "C1", "Landlord", aliases, "99887766", true, Instant.EPOCH, Optional.empty());
        aliases.add("someone else");
        assertThat(payee.aliases()).containsExactly("landlord");
    }

    @Test
    void aliasesMayBeEmpty() {
        Payee payee = new Payee("P2", "C1", "Electric Co", List.of(), "11223344", true, Instant.EPOCH, Optional.empty());
        assertThat(payee.aliases()).isEmpty();
    }
}
