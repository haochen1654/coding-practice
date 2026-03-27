import java.util.List;
import java.util.Map;
import src.RateLimiter;
import src.Request;
import src.Rule;

class Solution {

  public static void main(String[] args) throws Exception {
    Rule rule1 = new Rule("r1", Map.of("country", "US"),
                          5, // burst
                          1  // 1 req/sec
    );

    RateLimiter limiter = new RateLimiter(List.of(rule1));

    Request req = new Request("1.2.3.4", "US", System.currentTimeMillis());

    for (int i = 0; i < 10; i++) {
      boolean allowed = limiter.allow(req);
      System.out.println("Request " + i + ": " + allowed);
    }
  }
}