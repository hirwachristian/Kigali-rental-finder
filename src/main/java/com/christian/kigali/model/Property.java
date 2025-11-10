package com.christian.kigali.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "properties")
public class Property {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    @Column(nullable = false)
    private String title;

    @NotBlank(message = "Description is required")
    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @NotBlank(message = "Location is required")
    @Column(nullable = false)
    private String location;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    @Column(nullable = false)
    private Double price;

    @NotBlank(message = "Contact information is required")
    @Column(nullable = false)
    private String contactInfo;

    // Optional contact email (for direct email link)
    @Column
    private String contactEmail;

    @Column
    private String imagePath;

    @Column(nullable = false)
    private Boolean approved = false;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // NEW FIELDS FOR PHASE 1
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PropertyCategory category = PropertyCategory.APARTMENT;

    @Min(value = 0, message = "Bedrooms must be 0 or more")
    @Column(nullable = false)
    private Integer bedrooms = 1;

    @Min(value = 0, message = "Bathrooms must be 0 or more")
    @Column(nullable = false)
    private Integer bathrooms = 1;

    @Positive(message = "Area must be positive")
    private Double areaSqm;

    // NEW: Amenities fields
    @Column(nullable = false)
    private Boolean hasWifi = false;

    @Column(nullable = false)
    private Boolean hasParking = false;

    @Column(nullable = false)
    private Boolean isFurnished = false;

    @Column(nullable = false)
    private Boolean hasAirConditioning = false;

    // NEW: Premium property field for premium search functionality
    @Column(nullable = false)
    private Boolean premium = false;

    // Property Category Enum
    public enum PropertyCategory {
        APARTMENT("Apartment"),
        HOUSE("House"),
        ROOM("Room"),
        COMMERCIAL("Commercial Space");

        private final String displayName;

        PropertyCategory(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // Constructors
    public Property() {
        this.createdAt = LocalDateTime.now();
        // Initialize all boolean fields to avoid null pointers
        this.hasWifi = false;
        this.hasParking = false;
        this.isFurnished = false;
        this.hasAirConditioning = false;
        this.bedrooms = 1;
        this.bathrooms = 1;
        this.approved = false;
        this.premium = false;
    }

    public Property(String title, String description, String location, Double price,
            String contactInfo, User user) {
        this();
        this.title = title;
        this.description = description;
        this.location = location;
        this.price = price;
        this.contactInfo = contactInfo;
        this.user = user;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public Boolean getApproved() {
        return approved;
    }

    public void setApproved(Boolean approved) {
        this.approved = approved;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    // NEW GETTERS AND SETTERS
    public PropertyCategory getCategory() {
        return category;
    }

    public void setCategory(PropertyCategory category) {
        this.category = category;
    }

    public Integer getBedrooms() {
        return bedrooms;
    }

    public void setBedrooms(Integer bedrooms) {
        this.bedrooms = bedrooms;
    }

    public Integer getBathrooms() {
        return bathrooms;
    }

    public void setBathrooms(Integer bathrooms) {
        this.bathrooms = bathrooms;
    }

    public Double getAreaSqm() {
        return areaSqm;
    }

    public void setAreaSqm(Double areaSqm) {
        this.areaSqm = areaSqm;
    }

    public Boolean getHasWifi() {
        return hasWifi;
    }

    public void setHasWifi(Boolean hasWifi) {
        this.hasWifi = hasWifi != null ? hasWifi : false;
    }

    public Boolean getHasParking() {
        return hasParking;
    }

    public void setHasParking(Boolean hasParking) {
        this.hasParking = hasParking != null ? hasParking : false;
    }

    public Boolean getIsFurnished() {
        return isFurnished;
    }

    public void setIsFurnished(Boolean isFurnished) {
        this.isFurnished = isFurnished != null ? isFurnished : false;
    }

    public Boolean getHasAirConditioning() {
        return hasAirConditioning;
    }

    public void setHasAirConditioning(Boolean hasAirConditioning) {
        this.hasAirConditioning = hasAirConditioning != null ? hasAirConditioning : false;
    }

    // NEW: Premium getter and setter
    public Boolean getPremium() {
        return premium;
    }

    public void setPremium(Boolean premium) {
        this.premium = premium != null ? premium : false;
    }
}