package com.wealth.management.advisor.repository;

import com.wealth.management.advisor.entity.Advisor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdvisorRepository extends JpaRepository<Advisor, Long> {
    Optional<Advisor> findByEmail(String email);

    List<Advisor> findByStatus(String status);

    List<Advisor> findBySpecializationContaining(String specialization);

    List<Advisor> findByStatusOrderByAssetsUnderManagementDesc(String status);
}
