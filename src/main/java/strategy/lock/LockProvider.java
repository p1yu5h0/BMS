package strategy.lock;

public interface LockProvider {
    boolean tryLock(String key, String userId, long ttlMs);
    void unlock(String key);
    boolean isLockValid(String key);
    boolean isLockedBy(String key, String userId);
}
