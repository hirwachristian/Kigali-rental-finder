package com.christian.kigali.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.christian.kigali.model.Favorite;
import com.christian.kigali.model.Property;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    
    // Check if a property is in user's favorites
    boolean existsByUserIdAndPropertyId(Long userId, Long propertyId);
    
    // Find favorite by user and property
    Optional<Favorite> findByUserIdAndPropertyId(Long userId, Long propertyId);
    
    // Get all favorites for a user with property details
    @Query("SELECT f FROM Favorite f JOIN FETCH f.property WHERE f.user.id = :userId ORDER BY f.createdAt DESC")
    List<Favorite> findByUserIdWithProperties(@Param("userId") Long userId);
    
    // Get favorite properties for a user
    @Query("SELECT f.property FROM Favorite f WHERE f.user.id = :userId ORDER BY f.createdAt DESC")
    List<Property> findFavoritePropertiesByUserId(@Param("userId") Long userId);
    
    // Count favorites for a user
    long countByUserId(Long userId);
    
    // Remove favorite by user and property
    void deleteByUserIdAndPropertyId(Long userId, Long propertyId);
    
    // Remove all favorites for a property (when property is deleted)
    void deleteByPropertyId(Long propertyId);
    
    // Remove all favorites for a user (when user is deleted)
    void deleteByUserId(Long userId);
}