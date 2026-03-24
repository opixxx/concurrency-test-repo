package com.raceconditiontest.service;

import com.raceconditiontest.domain.Point;

public interface PointChargeUseCase {
	Point charge(Long userId, long amount);
}