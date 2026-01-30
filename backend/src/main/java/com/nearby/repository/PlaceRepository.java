package com.nearby.repository;

import com.nearbyservice.model.Place;
import com.nearbyservice.model.PlaceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlaceRepository extends JpaRepository<Place, Long> {
    List<Place> findByActiveTrue();
    List<Place> findByTypeAndActiveTrue(PlaceType type);
}
