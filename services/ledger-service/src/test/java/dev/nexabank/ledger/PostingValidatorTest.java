package dev.nexabank.ledger;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PostingValidatorTest {
  @Test void balancedJournal() {
    assertTrue(PostingValidator.isBalanced(List.of(new PostingValidator.Entry(new BigDecimal("500.00"), BigDecimal.ZERO), new PostingValidator.Entry(BigDecimal.ZERO, new BigDecimal("500.00")))));
  }
  @Test void unbalancedJournal() {
    assertFalse(PostingValidator.isBalanced(List.of(new PostingValidator.Entry(new BigDecimal("500.00"), BigDecimal.ZERO), new PostingValidator.Entry(BigDecimal.ZERO, new BigDecimal("499.00")))));
  }
}
