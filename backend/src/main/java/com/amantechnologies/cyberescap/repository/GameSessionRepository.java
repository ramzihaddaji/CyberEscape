package com.amantechnologies.cyberescap.repository;

import com.amantechnologies.cyberescap.entity.GameSession;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GameSessionRepository extends JpaRepository<GameSession, Long> {

	Optional<GameSession> findBySessionCode(String sessionCode);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select s from GameSession s where s.sessionCode = :sessionCode")
	Optional<GameSession> findBySessionCodeForUpdate(@Param("sessionCode") String sessionCode);
}
