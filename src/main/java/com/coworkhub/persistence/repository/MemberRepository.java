package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.enums.MemberStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    @EntityGraph(attributePaths = {"plan"})
    @Override
    List<Member> findAll();

    @EntityGraph(attributePaths = {"plan"})
    @Override
    Optional<Member> findById(Long id);

    @EntityGraph(attributePaths = {"plan"})
    @Query("""
        SELECT m FROM Member m
        WHERE (:nombre IS NULL OR LOWER(m.fullName) LIKE LOWER(CONCAT('%', :nombre, '%')))
          AND (:estado IS NULL OR m.status = :estado)
    """)
    List<Member> search(@Param("nombre") String nombre, @Param("estado") MemberStatus estado);

    boolean existsByDocumentNumber(String documentNumber);
    boolean existsByDocumentNumberAndIdNot(String documentNumber, Long id);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    boolean existsByPlanId(Long planId);
}
