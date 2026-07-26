package com.wealth.management.analytics.repository;

import com.wealth.management.analytics.entity.ClientSegment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClientSegmentRepository extends JpaRepository<ClientSegment, Long> {
    Optional<ClientSegment> findBySegmentName(String segmentName);

    List<ClientSegment> findByDominantRiskProfile(String riskProfile);

    List<ClientSegment> findByPrimaryStrategy(String strategy);

    List<ClientSegment> findAllOrderByTotalAUMDesc();

    List<ClientSegment> findAllOrderByClientCountDesc();
}
