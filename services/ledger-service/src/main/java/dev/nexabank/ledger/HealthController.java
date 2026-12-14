package dev.nexabank.ledger;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
public class HealthController {
  @GetMapping("/api/v1/ledger/status")
  public Map<String,String> status() { return Map.of("service", "ledger-service", "status", "starter-ready"); }
}
