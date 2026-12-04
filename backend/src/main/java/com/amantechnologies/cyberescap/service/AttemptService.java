package com.amantechnologies.cyberescap.service;

import com.amantechnologies.cyberescap.entity.Attempt;
import com.amantechnologies.cyberescap.repository.AttemptRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AttemptService {

	private final AttemptRepository attemptRepository;

	public AttemptService(AttemptRepository attemptRepository) {
		this.attemptRepository = attemptRepository;
	}

	public List<Attempt> findBySessionCode(String sessionCode) {
		return attemptRepository.findAllByGameSession_SessionCodeOrderByAttemptedAtAsc(sessionCode);
	}
}
