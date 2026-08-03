package com.mdtlabs.coreplatform.commonservice.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserChiefdom;

/**
 * Repository for user-chiefdom (upazila) assignment, used to resolve the chiefdom(s) a
 * chiefdom-scoped user (e.g. HE) is allocated to.
 */
@Repository(value = "userChiefdomRepo")
public interface UserChiefdomRepository extends JpaRepository<UserChiefdom, Long> {

    /**
     * Active, non-deleted chiefdom assignments for the given user.
     * <p>
     * Callers project to chiefdom ids in Java rather than via {@code @Query}: cql-service pins
     * antlr4-runtime to 4.9.1 (through info.cqframework:cql), which cannot deserialize the ATN of
     * Spring Data's ANTLR 4.13-generated HqlLexer. Any declared JPQL on a repository in this
     * package therefore fails cql-service startup. Derived queries use the Criteria API and are safe.
     */
    List<UserChiefdom> findByUserIdAndIsDeletedFalseAndIsActiveTrue(Long userId);
}
