package expert.nbt.nutrimind.support;

import expert.nbt.nutrimind.config.Credentials;
import java.util.*;
import java.util.concurrent.locks.*;
import org.testng.SkipException;

public final class AccountPool {
    private final ReentrantLock lock = new ReentrantLock(true);
    private final Condition available = lock.newCondition();
    private final Deque<Credentials> free;
    private final int capacity;

    public AccountPool(List<Credentials> users) {
        free = new ArrayDeque<>(users);
        capacity = users.size();
    }

    public List<Credentials> acquire(int count) {
        if (count < 0) throw new IllegalArgumentException("Negative account count");
        if (count > capacity) throw new SkipException("Test requires " + count + " configured accounts");
        lock.lock();
        try {
            while (free.size() < count) available.await();
            List<Credentials> lease = new ArrayList<>();
            for (int i = 0; i < count; i++) lease.add(free.removeFirst());
            return lease;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Account wait interrupted", e);
        } finally {
            lock.unlock();
        }
    }

    public void release(List<Credentials> lease) {
        lock.lock();
        try {
            free.addAll(lease);
            available.signalAll();
        } finally {
            lock.unlock();
        }
    }
}
