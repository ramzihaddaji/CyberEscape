package com.amantechnologies.cyberescap.repository;

import com.amantechnologies.cyberescap.entity.Challenge;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ChallengeRepository extends JpaRepository<Challenge, Long> {

	List<Challenge> findAllByMission_IdOrderByIdAsc(Long missionId);

	boolean existsByMission_Id(Long missionId);

	@Query("select c from Challenge c join c.mission m order by m.orderIndex asc, c.id asc")
	List<Challenge> findAllOrderedByMission();
}
