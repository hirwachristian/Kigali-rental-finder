package com.christian.kigali.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.christian.kigali.model.Property;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {
    
    List<Property> findByApprovedTrue();
    
    List<Property> findByApprovedFalse();
    
    List<Property> findByUserId(Long userId);
    
    // Add this method for favorite counts
    @Query("SELECT COUNT(f) FROM Favorite f WHERE f.property.id = :propertyId")
    Long countFavoritesByPropertyId(@Param("propertyId") Long propertyId);
    
    // Optional: Find properties by category
    List<Property> findByCategoryAndApprovedTrue(Property.PropertyCategory category);
    
    // Optional: Find properties by location (case-insensitive)
    @Query("SELECT p FROM Property p WHERE LOWER(p.location) LIKE LOWER(CONCAT('%', :location, '%')) AND p.approved = true")
    List<Property> findByLocationContainingIgnoreCaseAndApprovedTrue(@Param("location") String location);
    
    // NEW: Search method for homepage (location, category, maxPrice)
    @Query("SELECT p FROM Property p WHERE " +
           "(:location IS NULL OR LOWER(p.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:category IS NULL OR p.category = :category) AND " +
           "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
           "p.approved = true")
    List<Property> searchHomepageProperties(@Param("location") String location,
                                           @Param("category") Property.PropertyCategory category,
                                           @Param("maxPrice") Double maxPrice);
    
    // For backward compatibility with existing search
    @Query("SELECT p FROM Property p WHERE " +
           "(:location IS NULL OR LOWER(p.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
           "p.approved = true")
    List<Property> searchByLocationAndPrice(@Param("location") String location,
                                           @Param("minPrice") Double minPrice,
                                           @Param("maxPrice") Double maxPrice);
    
    // NEW: Premium properties search methods
    @Query("SELECT p FROM Property p WHERE " +
           "p.premium = true AND " +
           "p.approved = true AND " +
           "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR p.price <= :maxPrice)")
    List<Property> findPremiumPropertiesByPriceRange(@Param("minPrice") Integer minPrice, 
                                                    @Param("maxPrice") Integer maxPrice);
    
    @Query("SELECT p FROM Property p WHERE " +
           "p.premium = true AND " +
           "p.approved = true AND " +
           "(:minPrice IS NULL OR p.price >= :minPrice)")
    List<Property> findPremiumPropertiesByMinPrice(@Param("minPrice") Integer minPrice);
    
    // Find all premium properties
    List<Property> findByPremiumTrueAndApprovedTrue();
    
    // Find premium properties by category
    List<Property> findByPremiumTrueAndApprovedTrueAndCategory(Property.PropertyCategory category);
    
    // NEW: Find premium properties by location (case-insensitive)
    @Query("SELECT p FROM Property p WHERE " +
           "p.premium = true AND " +
           "p.approved = true AND " +
           "(:location IS NULL OR LOWER(p.location) LIKE LOWER(CONCAT('%', :location, '%')))")
    List<Property> findPremiumPropertiesByLocation(@Param("location") String location);
}