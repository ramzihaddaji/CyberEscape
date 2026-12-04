package com.amantechnologies.cyberescap.repository;

import com.amantechnologies.cyberescap.entity.Mission;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MissionRepository extends JpaRepository<Mission, Long> {

	List<Mission> findAllByOrderByOrderIndexAsc();

	Optional<Mission> findByOrderIndex(Integer orderIndex);
}
