package com.christian.kigali.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.christian.kigali.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    
    // NEW: Query to check if a property is in user's favorites (for Phase 2)
    @Query("SELECT CASE WHEN COUNT(f) > 0 THEN true ELSE false END " +
           "FROM User u JOIN u.favoriteProperties f WHERE u.id = :userId AND f.id = :propertyId")
    boolean isPropertyInFavorites(@Param("userId") Long userId, @Param("propertyId") Long propertyId);
    
    // NEW: Find user with favorites eagerly loaded (for Phase 2)
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.favoriteProperties WHERE u.id = :userId")
    Optional<User> findByIdWithFavorites(@Param("userId") Long userId);
}