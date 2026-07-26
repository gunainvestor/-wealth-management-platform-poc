package com.wealth.management.advisor.repository;

import com.wealth.management.advisor.entity.BookOfBusiness;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookOfBusinessRepository extends JpaRepository<BookOfBusiness, Long> {
    List<BookOfBusiness> findByAdvisorId(Long advisorId);

    List<BookOfBusiness> findByAdvisorIdAndRelationshipStatus(Long advisorId, String relationshipStatus);

    List<BookOfBusiness> findByClientId(Long clientId);

    List<BookOfBusiness> findByPortfolioId(Long portfolioId);

    long countByAdvisorId(Long advisorId);

    long countByAdvisorIdAndRelationshipStatus(Long advisorId, String relationshipStatus);
}
