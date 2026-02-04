package com.quickserve.repository;

import com.quickserve.entity.ServiceProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProviderRepository extends JpaRepository<ServiceProvider, Integer> {
    Optional<ServiceProvider> findByEmail(String email);
    boolean existsByEmail(String email);
    
    List<ServiceProvider> findByServiceType(String serviceType);
    List<ServiceProvider> findByLocation(String location);
    List<ServiceProvider> findByAvailability(String availability);
    List<ServiceProvider> findByServiceTypeAndLocation(String serviceType, String location);
    
    @Query("SELECT p FROM ServiceProvider p WHERE p.serviceType = :serviceType ORDER BY p.rating DESC")
    List<ServiceProvider> findTopRatedByServiceType(String serviceType);
}

