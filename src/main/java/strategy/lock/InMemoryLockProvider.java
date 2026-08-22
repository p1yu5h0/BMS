package strategy.lock;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class InMemoryLockProvider implements LockProvider {

    private static class Expiry{
        final long deadLine;
        final String owner;
        public Expiry(long deadLine, String owner) {
            this.deadLine = deadLine;
            this.owner = owner;
        }
    }

    private final ConcurrentHashMap<String, Expiry> locks = new ConcurrentHashMap<>();

    private final ScheduledExecutorService sweeper = Executors.newScheduledThreadPool(1);

    public InMemoryLockProvider() {
        sweeper.scheduleAtFixedRate(this::sweep, 1, 1, TimeUnit.MINUTES);
    }

    private void sweep() {
        long now = System.currentTimeMillis();
        locks.entrySet().removeIf(entry -> entry.getValue().deadLine <= now);
    }


    //key: showId + seatId
    @Override
    public boolean tryLock(String key, String userId, long ttlMs) {
        long now =  System.currentTimeMillis();
        Expiry expiry = new Expiry(now + ttlMs, userId);
        return locks.compute(key, (k, v) -> (v==null || v.deadLine <= now) ? expiry : v) == expiry;
    }

    @Override
    public void unlock(String key) {
        locks.remove(key);
    }

    @Override
    public boolean isLockValid(String key) {
        Expiry expiry = locks.get(key);
        return expiry != null && expiry.deadLine > System.currentTimeMillis();
    }

    @Override
    public boolean isLockedBy(String key, String userId) {
        Expiry expiry = locks.get(key);
        return expiry != null && expiry.owner != null && expiry.owner.equals(userId);
    }
}
