package com.amantechnologies.cyberescap.service;

import com.amantechnologies.cyberescap.entity.Challenge;
import com.amantechnologies.cyberescap.repository.ChallengeRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ChallengeService {

	private final ChallengeRepository challengeRepository;

	public ChallengeService(ChallengeRepository challengeRepository) {
		this.challengeRepository = challengeRepository;
	}

	public List<Challenge> findByMissionId(Long missionId) {
		return challengeRepository.findAllByMission_IdOrderByIdAsc(missionId);
	}
}
