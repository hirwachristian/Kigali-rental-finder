package com.christian.kigali.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.christian.kigali.model.PropertyImage;

public interface PropertyImageRepository extends JpaRepository<PropertyImage, Long> {
    List<PropertyImage> findByPropertyIdOrderBySortOrderAsc(Long propertyId);
}
