package com.raceconditiontest.service.impl;

import org.springframework.stereotype.Service;

import com.raceconditiontest.domain.Point;
import com.raceconditiontest.service.PointChargeUseCase;
import com.raceconditiontest.service.PointCommandService;

import lombok.RequiredArgsConstructor;

@Service("synchronizedPointService")
@RequiredArgsConstructor
public class SynchronizedPointService implements PointChargeUseCase {

	private final PointCommandService pointCommandService;

	@Override
	public synchronized Point charge(Long userId, long amount) {
		return pointCommandService.charge(userId, amount);
	}


}
