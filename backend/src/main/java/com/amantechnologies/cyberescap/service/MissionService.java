package com.amantechnologies.cyberescap.service;

import com.amantechnologies.cyberescap.entity.Mission;
import com.amantechnologies.cyberescap.repository.MissionRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MissionService {

	private final MissionRepository missionRepository;

	public MissionService(MissionRepository missionRepository) {
		this.missionRepository = missionRepository;
	}

	public List<Mission> findAllOrdered() {
		return missionRepository.findAllByOrderByOrderIndexAsc();
	}

	public Optional<Mission> findById(Long id) {
		return missionRepository.findById(id);
	}
}
