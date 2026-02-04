package com.quickserve.repository;

import com.quickserve.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Integer> {
    List<Complaint> findByUserIdOrderByCreatedAtDesc(Integer userId);
    List<Complaint> findByStatusOrderByCreatedAtDesc(String status);
    Long countByUserIdAndStatus(Integer userId, String status);
    void deleteByProviderId(Integer providerId);
void deleteByUserId(Integer userId);

}
