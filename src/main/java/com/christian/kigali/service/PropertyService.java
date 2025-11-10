package com.christian.kigali.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.christian.kigali.model.Property;
import com.christian.kigali.model.PropertyImage;
import com.christian.kigali.model.User;
import com.christian.kigali.repository.FavoriteRepository;
import com.christian.kigali.repository.PropertyImageRepository;
import com.christian.kigali.repository.PropertyRepository;

@Service
public class PropertyService {

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private FavoritesService favoritesService;

    @Autowired
    private PropertyImageRepository propertyImageRepository;

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Value("${file.upload-dir:uploads/}")
    private String uploadDir;

    // PROPERTY CRUD OPERATIONS

    public List<Property> getAllApprovedProperties() {
        return propertyRepository.findByApprovedTrue();
    }

    public List<Property> getPendingProperties() {
        return propertyRepository.findByApprovedFalse();
    }

    // NEW: Simplified search for homepage
    public List<Property> searchHomepageProperties(String location, Property.PropertyCategory category, Double maxPrice) {
        if (location == null && category == null && maxPrice == null) {
            return getAllApprovedProperties();
        }
        
        // Use the new repository method
        return propertyRepository.searchHomepageProperties(location, category, maxPrice);
    }

    // NEW: Premium properties search with all filters
    public List<Property> searchPremiumProperties(String location, Property.PropertyCategory category, Integer minPrice, Integer maxPrice) {
        // Get all premium properties first
        List<Property> premiumProperties = propertyRepository.findByPremiumTrueAndApprovedTrue();
        
        // Apply filters
        return premiumProperties.stream()
                .filter(p -> location == null || location.trim().isEmpty() ||
                        p.getLocation().toLowerCase().contains(location.toLowerCase()))
                .filter(p -> category == null || p.getCategory() == category)
                .filter(p -> minPrice == null || p.getPrice() >= minPrice)
                .filter(p -> maxPrice == null || p.getPrice() <= maxPrice)
                .collect(Collectors.toList());
    }

    // Enhanced search with all new filters
    public List<Property> searchProperties(String location, Double minPrice, Double maxPrice,
            String category, Integer minBedrooms, Integer maxBedrooms,
            Boolean hasWifi, Boolean hasParking, Boolean isFurnished) {
        // Set default values for null parameters
        final double minPriceValue = (minPrice != null) ? minPrice : 0.0;
        final double maxPriceValue = (maxPrice != null) ? maxPrice : Double.MAX_VALUE;
        final int minBedroomsValue = (minBedrooms != null) ? minBedrooms : 0;
        final int maxBedroomsValue = (maxBedrooms != null) ? maxBedrooms : Integer.MAX_VALUE;

        // Get all approved properties first
        List<Property> properties = propertyRepository.findByApprovedTrue();

        // Apply filters - using the final variables with default values
        return properties.stream()
                .filter(p -> location == null || location.trim().isEmpty() ||
                        p.getLocation().toLowerCase().contains(location.toLowerCase()))
                .filter(p -> p.getPrice() >= minPriceValue && p.getPrice() <= maxPriceValue)
                .filter(p -> category == null || category.trim().isEmpty() ||
                        p.getCategory().name().equalsIgnoreCase(category))
                .filter(p -> p.getBedrooms() >= minBedroomsValue && p.getBedrooms() <= maxBedroomsValue)
                .filter(p -> hasWifi == null || Boolean.TRUE.equals(p.getHasWifi()) == Boolean.TRUE.equals(hasWifi))
                .filter(p -> hasParking == null
                        || Boolean.TRUE.equals(p.getHasParking()) == Boolean.TRUE.equals(hasParking))
                .filter(p -> isFurnished == null
                        || Boolean.TRUE.equals(p.getIsFurnished()) == Boolean.TRUE.equals(isFurnished))
                .collect(Collectors.toList());
    }

    // Overloaded method for backward compatibility
    public List<Property> searchProperties(String location, Double minPrice, Double maxPrice) {
        return searchProperties(location, minPrice, maxPrice, null, null, null, null, null, null);
    }

    // NEW: Premium properties search methods
    public List<Property> findPremiumPropertiesByPriceRange(Integer minPrice, Integer maxPrice) {
        if (minPrice == null) minPrice = 0;
        
        if (maxPrice != null && maxPrice > 0) {
            return propertyRepository.findPremiumPropertiesByPriceRange(minPrice, maxPrice);
        } else {
            return propertyRepository.findPremiumPropertiesByMinPrice(minPrice);
        }
    }

    public List<Property> findByPriceRange(Integer minPrice, Integer maxPrice) {
        if (minPrice == null) minPrice = 0;
        
        if (maxPrice != null && maxPrice > 0) {
            return propertyRepository.searchByLocationAndPrice(null, minPrice.doubleValue(), maxPrice.doubleValue());
        } else {
            // For simplicity, we'll use a large number as max price
            return propertyRepository.searchByLocationAndPrice(null, minPrice.doubleValue(), 10000000.0);
        }
    }

    public List<Property> getAllPremiumProperties() {
        return propertyRepository.findByPremiumTrueAndApprovedTrue();
    }

    public Property saveProperty(Property property, MultipartFile imageFile) throws IOException {
        // Backward-compatible: single file upload path
        if (imageFile != null && !imageFile.isEmpty()) {
            String fileName = saveImage(imageFile);
            property.setImagePath(fileName);
        }
        return propertyRepository.save(property);
    }

    public Property savePropertyWithImages(Property property, MultipartFile[] imageFiles) throws IOException {
        Property saved = propertyRepository.save(property);
        if (imageFiles != null && imageFiles.length > 0) {
            int order = 0;
            for (MultipartFile file : imageFiles) {
                if (file == null || file.isEmpty())
                    continue;
                String path = saveImage(file);
                // set first image as cover for existing UI
                if (order == 0) {
                    saved.setImagePath(path);
                    saved = propertyRepository.save(saved);
                }
                PropertyImage pi = new PropertyImage();
                pi.setProperty(saved);
                pi.setImagePath(path);
                pi.setSortOrder(order++);
                propertyImageRepository.save(pi);
            }
        }
        return saved;
    }

    private String saveImage(MultipartFile imageFile) throws IOException {
        String fileName = UUID.randomUUID().toString() + "_" + imageFile.getOriginalFilename();
        Path uploadPath = Paths.get(uploadDir);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        Path filePath = uploadPath.resolve(fileName);
        Files.copy(imageFile.getInputStream(), filePath);

        return "/uploads/" + fileName;
    }

    public List<PropertyImage> getImagesForProperty(Long propertyId) {
        return propertyImageRepository.findByPropertyIdOrderBySortOrderAsc(propertyId);
    }

    public void approveProperty(Long id) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Property not found"));
        property.setApproved(true);
        propertyRepository.save(property);
    }

    public void deleteProperty(Long id) {
        // Remove dependent rows to avoid FK constraint violations
        try {
            favoriteRepository.deleteByPropertyId(id);
        } catch (Exception ignored) {
        }
        try {
            // Optionally, remove stored image records
            // Note: property images are not strictly required for deletion, but safe to
            // clear
            var images = propertyImageRepository.findByPropertyIdOrderBySortOrderAsc(id);
            if (images != null && !images.isEmpty()) {
                propertyImageRepository.deleteAll(images);
            }
        } catch (Exception ignored) {
        }
        propertyRepository.deleteById(id);
    }

    public Optional<Property> findById(Long id) {
        return propertyRepository.findById(id);
    }

    public List<Property> getUserProperties(Long userId) {
        return propertyRepository.findByUserId(userId);
    }

    // New method for dashboard - get properties by user
    public List<Property> getPropertiesByUser(User user) {
        return propertyRepository.findByUserId(user.getId());
    }

    // FAVORITES-RELATED METHODS

    /**
     * Check if a property is in user's favorites
     */
    public boolean isPropertyInUserFavorites(Long propertyId, Long userId) {
        if (userId == null) {
            return false;
        }
        return favoritesService.isPropertyInFavorites(userId, propertyId);
    }

    /**
     * Get favorite count for a property (how many users favorited this property)
     */
    public Long getFavoriteCount(Long propertyId) {
        return propertyRepository.countFavoritesByPropertyId(propertyId);
    }

    /**
     * Get user's favorite properties
     */
    public List<Property> getUserFavorites(Long userId) {
        return favoritesService.getUserFavorites(userId);
    }

    /**
     * Toggle favorite status for a property
     */
    public boolean toggleFavorite(Long userId, Long propertyId) {
        return favoritesService.toggleFavorite(userId, propertyId);
    }

    /**
     * Add property to user's favorites
     */
    public void addToFavorites(Long userId, Long propertyId) {
        favoritesService.addToFavorites(userId, propertyId);
    }

    /**
     * Remove property from user's favorites
     */
    public void removeFromFavorites(Long userId, Long propertyId) {
        favoritesService.removeFromFavorites(userId, propertyId);
    }

    /**
     * Get favorite count for a user (how many properties user has favorited)
     */
    public long getUserFavoriteCount(Long userId) {
        if (userId == null)
            return 0;
        return favoritesService.getFavoriteCount(userId);
    }

    /**
     * Check if user has any favorites
     */
    public boolean userHasFavorites(Long userId) {
        return favoritesService.getFavoriteCount(userId) > 0;
    }
}