package com.travelbooking.repository;

import com.travelbooking.model.TouristPackage;
import com.travelbooking.model.PackageStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TouristPackageRepository extends JpaRepository<TouristPackage, Long> {
    List<TouristPackage> findByStatus(PackageStatus status);
}
