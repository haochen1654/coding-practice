package src;

import java.util.Map;

public class Rule {
  String id;
  Map<String, String> ruleMap;
  int capacity;
  int refillRate;

  public Rule(String id, Map<String, String> ruleMap, int capacity,
              int refillRate) {
    this.id = id;
    this.ruleMap = ruleMap;
    this.capacity = capacity;
    this.refillRate = refillRate;
  }
}
