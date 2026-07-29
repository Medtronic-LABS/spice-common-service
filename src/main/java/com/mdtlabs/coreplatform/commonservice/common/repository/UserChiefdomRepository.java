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

    /** Active, non-deleted chiefdom ids for the given user. */
    List<Long> findChiefdomIdByUserIdAndIsDeletedFalseAndIsActiveTrue(Long userId);
}
