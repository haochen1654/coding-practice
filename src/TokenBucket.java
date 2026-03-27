package src;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class TokenBucket {
  private final int capacity;
  private final int refillRate;

  private double tokens;
  private long lastRefillTime;

  private final ReentrantLock bucketLock;

  public TokenBucket(int capacity, int refillRate) {
    this.capacity = capacity;
    this.refillRate = refillRate;
    this.tokens = capacity;
    this.lastRefillTime = System.nanoTime();
    this.bucketLock = new ReentrantLock();
  }

  public boolean allowRequest() throws Exception {
    boolean acquired = false;
    try {
      acquired = bucketLock.tryLock(500, TimeUnit.MILLISECONDS);
      if (acquired) {
        refill();
        if (tokens >= 1) {
          tokens -= 1;
          return true;
        }
      }
      return false;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      return false;
    } finally {
      if (acquired) {
        bucketLock.unlock();
      }
    }
  }

  private void refill() {
    long now = System.nanoTime();
    double seconds = (now - lastRefillTime) / 1e9;

    double newTokens = seconds * refillRate;
    tokens = Math.min(capacity, tokens + newTokens);

    lastRefillTime = now;
  }
}
