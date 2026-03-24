package com.raceconditiontest.service.impl;

import java.util.concurrent.ThreadLocalRandom;

import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import com.raceconditiontest.domain.Point;
import com.raceconditiontest.service.PointChargeUseCase;
import com.raceconditiontest.service.PointOptimisticCommandService;

import lombok.RequiredArgsConstructor;

@Service("optimisticLockPointService")
@RequiredArgsConstructor
public class OptimisticLockPointService implements PointChargeUseCase {
	private static final int MAX_RETRIES = 4;
	private static final long BASE_DELAY_MS = 50L;
	private static final long MAX_DELAY_MS = 800L;

	private final PointOptimisticCommandService pointOptimisticCommandService;

	@Override
	public Point charge(Long userId, long amount) {
		int attempt = 0;

		while (true) {
			try {
				return pointOptimisticCommandService.charge(userId, amount);
			} catch (ObjectOptimisticLockingFailureException e) {
				if (attempt >= MAX_RETRIES) {
					throw e;
				}
				long delay = calculateFullJitterDelay(attempt);
				sleep(delay);
				attempt++;
			}
		}
	}

	private long calculateFullJitterDelay(int attempt) {
		long exponential = BASE_DELAY_MS * (1L << attempt);
		long capped = Math.min(exponential, MAX_DELAY_MS);
		return ThreadLocalRandom.current().nextLong(capped + 1);
	}

	private void sleep(long delay) {
		try {
			Thread.sleep(delay);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("재시도 대기 중 인터럽트 발생", e);
		}
	}
}
