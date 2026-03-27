package src;
import java.util.*;
import java.util.Map;
import java.util.concurrent.*;
import src.Rule;

class KeyBuilder {
  public static String build(Rule rule, Request req) {
    StringBuilder sb = new StringBuilder();

    rule.ruleMap.forEach(
        (String key, String value) -> { sb.append(req.get(key)).append("|"); });

    return sb.toString();
  }
}

class RuleMatcher {
  public static boolean match(Rule rule, Request req) {
    for (Map.Entry<String, String> entry : rule.ruleMap.entrySet()) {
      String key = entry.getKey();
      String value = entry.getValue();

      if (!value.equals(req.get(key))) {
        return false; // 直接短路
      }
    }
    return true;
  }
}

public class RateLimiter {

  private final List<Rule> rules;

  // (ruleId + identityKey) -> TokenBucket
  private final Map<String, TokenBucket> buckets = new ConcurrentHashMap<>();

  public RateLimiter(List<Rule> rules) { this.rules = rules; }

  public boolean allow(Request req) throws Exception {

    for (Rule rule : rules) {

      if (!RuleMatcher.match(rule, req)) {
        continue;
      }

      String identityKey = KeyBuilder.build(rule, req);
      String bucketKey = rule.id + ":" + identityKey;

      TokenBucket bucket = buckets.computeIfAbsent(
          bucketKey, k -> new TokenBucket(rule.capacity, rule.refillRate));
      if (!bucket.allowRequest()) {
        return false; // 任意 rule 拒绝 → 拒绝
      }
    }

    return true;
  }
}
