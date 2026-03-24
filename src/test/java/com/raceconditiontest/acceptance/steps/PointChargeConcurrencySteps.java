package com.raceconditiontest.acceptance.steps;

import com.raceconditiontest.domain.Point;
import com.raceconditiontest.repository.PointRepository;
import com.raceconditiontest.service.PointChargeUseCase;

import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

public class PointChargeConcurrencySteps {

	@Autowired
	private ApplicationContext applicationContext;

	@Autowired
	private PointRepository pointRepository;

	private final AtomicInteger successCount = new AtomicInteger(0);
	private final AtomicInteger failureCount = new AtomicInteger(0);
	private final List<Throwable> exceptions = new CopyOnWriteArrayList<>();

	private Long userId;
	private long lastBalance;

	@Before
	public void setUp() {
		successCount.set(0);
		failureCount.set(0);
		exceptions.clear();
		userId = null;
		lastBalance = 0L;
	}

	@Given("사용자 {long}번의 포인트 잔액이 {long}원이다")
	public void initPoint(Long userId, Long balance) {
		this.userId = userId;

		Point point = pointRepository.findByUserId(userId)
			.orElseGet(() -> pointRepository.save(new Point(userId, 0L)));

		point.setBalance(balance);
		pointRepository.save(point);
	}

	@When("{string} 전략으로 {int}명이 동시에 {long}원씩 충전한다")
	public void chargeConcurrently(String serviceBeanName, Integer threadCount, Long amount) throws Exception {
		PointChargeUseCase pointChargeUseCase =
			applicationContext.getBean(serviceBeanName, PointChargeUseCase.class);

		ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
		CountDownLatch readyLatch = new CountDownLatch(threadCount);
		CountDownLatch startLatch = new CountDownLatch(1);
		CountDownLatch doneLatch = new CountDownLatch(threadCount);

		for (int i = 0; i < threadCount; i++) {
			executorService.submit(() -> {
				readyLatch.countDown();
				try {
					startLatch.await();
					pointChargeUseCase.charge(userId, amount);
					successCount.incrementAndGet();
				} catch (Throwable e) {
					failureCount.incrementAndGet();
					exceptions.add(e);
				} finally {
					doneLatch.countDown();
				}
			});
		}

		readyLatch.await();
		startLatch.countDown();
		doneLatch.await();

		executorService.shutdown();
		executorService.awaitTermination(5, TimeUnit.SECONDS);

		Point point = pointRepository.findByUserId(userId)
			.orElseThrow(() -> new IllegalArgumentException("포인트 정보를 찾을 수 없습니다. userId=" + userId));

		lastBalance = point.getBalance();
	}

	@Then("총 성공 요청 수는 {int}건이어야 한다")
	public void successCountShouldBe(Integer expected) {
		assertThat(successCount.get()).isEqualTo(expected);
	}

	@And("총 실패 요청 수는 {int}건이어야 한다")
	public void failureCountShouldBe(Integer expected) {
		if (!exceptions.isEmpty()) {
			exceptions.forEach(Throwable::printStackTrace);
		}
		assertThat(failureCount.get()).isEqualTo(expected);
	}

	@And("사용자 {long}번의 최종 포인트 잔액은 {long}원이어야 한다")
	public void finalBalanceShouldBe(Long userId, Long expected) {
		assertThat(this.userId).isEqualTo(userId);
		assertThat(lastBalance).isEqualTo(expected);
	}
}