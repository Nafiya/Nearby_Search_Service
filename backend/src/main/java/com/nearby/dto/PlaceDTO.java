package com.nearby.dto;

import com.nearbyservice.model.PlaceType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlaceDTO {
    private Long id;
    private String name;
    private String description;
    private Double latitude;
    private Double longitude;
    private String address;
    private PlaceType type;
    private String imageUrl;
    private Double rating;
    private String priceRange;
    private String phoneNumber;
    private Double distance; // distance from user in kilometers
}
