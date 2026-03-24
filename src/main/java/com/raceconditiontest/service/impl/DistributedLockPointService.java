package com.raceconditiontest.service.impl;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.raceconditiontest.domain.Point;
import com.raceconditiontest.lock.FakeRedisLock;
import com.raceconditiontest.service.PointChargeUseCase;
import com.raceconditiontest.service.PointCommandService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service("distributedLockPointService")
@RequiredArgsConstructor
public class DistributedLockPointService implements PointChargeUseCase {

	private static final long LEASE_MILLIS = 2000L;
	private static final long MAX_WAIT_MILLIS = 5000L;

	private final FakeRedisLock fakeRedisLock;
	private final PointCommandService pointCommandService;

	@Override
	public Point charge(Long userId, long amount) {
		String key = generateLockKey(userId);
		String owner = UUID.randomUUID().toString();

		log.info("분산 락 획득 시도 key={}, owner={}", key, owner);

		boolean locked = fakeRedisLock.tryLockWithPubSub(key, owner, LEASE_MILLIS, MAX_WAIT_MILLIS);

		if (!locked) {
			log.warn("분산 락 획득 실패 key={}, owner={}", key, owner);
			throw new IllegalStateException("분산 락 획득에 실패했습니다. key=" + key);
		}

		log.info("분산 락 획득 성공 key={}, owner={}", key, owner);

		try {
			return pointCommandService.charge(userId, amount);
		} finally {
			fakeRedisLock.unlock(key, owner);
			log.info("분산 락 해제 완료 key={}, owner={}", key, owner);
		}
	}

	private String generateLockKey(Long userId) {
		return "point:charge:" + userId;
	}
}