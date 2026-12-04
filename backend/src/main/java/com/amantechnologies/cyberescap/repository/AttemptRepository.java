package com.amantechnologies.cyberescap.repository;

import com.amantechnologies.cyberescap.entity.Attempt;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {

	List<Attempt> findAllByGameSession_SessionCodeOrderByAttemptedAtAsc(String sessionCode);
}
