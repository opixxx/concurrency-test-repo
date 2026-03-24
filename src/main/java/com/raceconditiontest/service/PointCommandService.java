package com.raceconditiontest.service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.raceconditiontest.domain.Point;
import com.raceconditiontest.repository.PointRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PointCommandService {

	private final PointRepository pointRepository;

	@Transactional
	public Point charge(Long userId, long amount) {
		Point point = pointRepository.findByUserId(userId)
			.orElseThrow(() -> new IllegalArgumentException("포인트 정보를 찾을 수 없습니다. userId=" + userId));

		long currentBalance = point.getBalance();

		try {
			Thread.sleep(200);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("포인트 충전 중 인터럽트 발생", e);
		}

		point.setBalance(currentBalance + amount);
		return pointRepository.save(point);
	}
}