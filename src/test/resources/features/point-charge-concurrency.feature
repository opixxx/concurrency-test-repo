Feature: 포인트 충전 동시성 제어

  Scenario Outline: 10명이 동시에 포인트를 충전할 때 전략별로 정합성이 보장된다
    Given 사용자 1번의 포인트 잔액이 0원이다
    When "<serviceName>" 전략으로 10명이 동시에 100원씩 충전한다
    Then 총 성공 요청 수는 10건이어야 한다
    And 총 실패 요청 수는 0건이어야 한다
    And 사용자 1번의 최종 포인트 잔액은 1000원이어야 한다

    Examples:
      | serviceName                 |
      | synchronizedPointService    |
      | reentrantLockPointService   |
      | pessimisticLockPointService |
      | distributedLockPointService |

  Scenario: 낙관적 락은 5명이 동시에 충돌해도 재시도로 결국 모두 성공한다
    Given 사용자 1번의 포인트 잔액이 0원이다
    When "optimisticLockPointService" 전략으로 5명이 동시에 100원씩 충전한다
    Then 총 성공 요청 수는 5건이어야 한다
    And 총 실패 요청 수는 0건이어야 한다
    And 사용자 1번의 최종 포인트 잔액은 500원이어야 한다