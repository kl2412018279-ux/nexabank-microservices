package dev.nexabank.ledger;
import java.math.BigDecimal;
import java.util.List;
public final class PostingValidator {
  private PostingValidator() {}
  public record Entry(BigDecimal debit, BigDecimal credit) {}
  public static boolean isBalanced(List<Entry> entries) {
    if (entries == null || entries.size() < 2) return false;
    BigDecimal debits = BigDecimal.ZERO, credits = BigDecimal.ZERO;
    for (Entry e : entries) {
      if (e == null || e.debit() == null || e.credit() == null || e.debit().signum() < 0 || e.credit().signum() < 0 || (e.debit().signum() > 0 && e.credit().signum() > 0)) return false;
      debits = debits.add(e.debit()); credits = credits.add(e.credit());
    }
    return debits.signum() > 0 && debits.compareTo(credits) == 0;
  }
}
