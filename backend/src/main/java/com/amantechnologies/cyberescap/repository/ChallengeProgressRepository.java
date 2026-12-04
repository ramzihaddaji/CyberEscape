package com.amantechnologies.cyberescap.repository;

import com.amantechnologies.cyberescap.entity.ChallengeProgress;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChallengeProgressRepository extends JpaRepository<ChallengeProgress, Long> {

	Optional<ChallengeProgress> findByGameSession_IdAndChallenge_Id(Long gameSessionId, Long challengeId);

	List<ChallengeProgress> findAllByGameSession_Id(Long gameSessionId);
}
