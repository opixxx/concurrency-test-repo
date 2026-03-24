package com.raceconditiontest.lock;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import org.springframework.stereotype.Component;

@Component
public class FakeRedisLock {

	private final Map<String, LockEntry> locks = new ConcurrentHashMap<>();

	public boolean tryLock(String key, String owner, long leaseMillis) {
		LockEntry entry = locks.computeIfAbsent(key, k -> new LockEntry());

		entry.mutex.lock();
		try {
			expireIfNeeded(entry);

			if (entry.owner == null) {
				entry.owner = owner;
				entry.expiresAt = System.currentTimeMillis() + leaseMillis;
				return true;
			}

			return false;
		} finally {
			entry.mutex.unlock();
		}
	}

	/**
	 * Pub/Sub 스타일 대기:
	 * - 락이 이미 있으면 condition await()
	 * - unlock 또는 TTL 만료로 signal 받으면 다시 획득 시도
	 */
	public boolean tryLockWithPubSub(String key, String owner, long leaseMillis, long maxWaitMillis) {
		LockEntry entry = locks.computeIfAbsent(key, k -> new LockEntry());
		long deadline = System.currentTimeMillis() + maxWaitMillis;

		entry.mutex.lock();
		try {
			while (true) {
				expireIfNeeded(entry);

				if (entry.owner == null) {
					entry.owner = owner;
					entry.expiresAt = System.currentTimeMillis() + leaseMillis;
					return true;
				}

				long now = System.currentTimeMillis();
				long remainingWait = deadline - now;
				if (remainingWait <= 0) {
					return false;
				}

				long ttlRemaining = Math.max(1L, entry.expiresAt - now);
				long awaitMillis = Math.min(remainingWait, ttlRemaining);

				try {
					entry.released.await(awaitMillis, TimeUnit.MILLISECONDS);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new IllegalStateException("락 대기 중 인터럽트 발생", e);
				}
			}
		} finally {
			entry.mutex.unlock();
		}
	}

	public void unlock(String key, String owner) {
		LockEntry entry = locks.get(key);
		if (entry == null) {
			return;
		}

		entry.mutex.lock();
		try {
			expireIfNeeded(entry);

			if (entry.owner == null) {
				entry.released.signalAll();
				return;
			}

			if (!entry.owner.equals(owner)) {
				throw new IllegalStateException("락 소유자가 아닌 요청이 unlock을 시도했습니다.");
			}

			entry.owner = null;
			entry.expiresAt = 0L;
			entry.released.signalAll(); // Pub/Sub publish 역할
		} finally {
			entry.mutex.unlock();
		}
	}

	public boolean isLocked(String key) {
		LockEntry entry = locks.get(key);
		if (entry == null) {
			return false;
		}

		entry.mutex.lock();
		try {
			expireIfNeeded(entry);
			return entry.owner != null;
		} finally {
			entry.mutex.unlock();
		}
	}

	private void expireIfNeeded(LockEntry entry) {
		long now = System.currentTimeMillis();
		if (entry.owner != null && entry.expiresAt <= now) {
			entry.owner = null;
			entry.expiresAt = 0L;
			entry.released.signalAll(); // TTL 만료도 unlock publish처럼 취급
		}
	}

	private static class LockEntry {
		private final ReentrantLock mutex = new ReentrantLock();
		private final Condition released = mutex.newCondition();

		private String owner;
		private long expiresAt;
	}
}