package com.raceconditiontest.service.impl;

import java.util.concurrent.locks.ReentrantLock;

import org.springframework.stereotype.Service;

import com.raceconditiontest.domain.Point;
import com.raceconditiontest.service.PointChargeUseCase;
import com.raceconditiontest.service.PointCommandService;

import lombok.RequiredArgsConstructor;

@Service("reentrantLockPointService")
@RequiredArgsConstructor
public class ReentrantLockPointService implements PointChargeUseCase {

	private final PointCommandService pointCommandService;
	private final ReentrantLock lock = new ReentrantLock();

	@Override
	public Point charge(Long userId, long amount) {
		lock.lock();
		try {
			return pointCommandService.charge(userId, amount);
		} finally {
			lock.unlock();
		}
	}
}
