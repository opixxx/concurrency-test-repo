package com.raceconditiontest.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.raceconditiontest.domain.Point;

import jakarta.persistence.LockModeType;

public interface PointRepository extends JpaRepository<Point, Long> {

	Optional<Point> findByUserId(Long userId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
		SELECT p
		FROM Point p
		WHERE p.userId = :userId
	""")
	Optional<Point> findByUserIdForUpdate(@Param("userId") Long userId);
}
