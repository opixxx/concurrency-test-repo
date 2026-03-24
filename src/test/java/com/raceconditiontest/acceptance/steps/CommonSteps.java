package com.raceconditiontest.acceptance.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

import static org.assertj.core.api.Assertions.assertThat;

public class CommonSteps {

	private boolean ready;

	@Given("테스트 환경이 준비되어 있다")
	public void givenReady() {
		ready = true;
	}

	@Then("테스트 환경이 정상 동작한다")
	public void thenReady() {
		assertThat(ready).isTrue();
	}
}