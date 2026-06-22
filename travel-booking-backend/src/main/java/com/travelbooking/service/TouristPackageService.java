package com.travelbooking.service;

import com.travelbooking.dto.TouristPackageRequest;
import com.travelbooking.dto.TouristPackageResponse;
import com.travelbooking.exception.BadRequestException;
import com.travelbooking.exception.ResourceNotFoundException;
import com.travelbooking.model.PackageStatus;
import com.travelbooking.model.TouristPackage;
import com.travelbooking.repository.PackageBookingRepository;
import com.travelbooking.repository.TouristPackageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TouristPackageService {

    private final TouristPackageRepository packageRepository;
    private final PackageBookingRepository packageBookingRepository;

    public TouristPackageService(
            TouristPackageRepository packageRepository,
            PackageBookingRepository packageBookingRepository) {
        this.packageRepository = packageRepository;
        this.packageBookingRepository = packageBookingRepository;
    }

    public List<TouristPackageResponse> getApprovedPackages() {
        return packageRepository.findByStatus(PackageStatus.APPROVED)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<TouristPackageResponse> getAllPackages() {
        return packageRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public TouristPackageResponse getById(Long id) {
        TouristPackage pkg = packageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Package not found"));
        return toResponse(pkg);
    }

    @Transactional
    public TouristPackageResponse createPackage(TouristPackageRequest request) {
        TouristPackage pkg = new TouristPackage();
        applyRequest(pkg, request);
        if (pkg.getAvailableSpots() == 0) {
            pkg.setAvailableSpots(pkg.getMaxParticipants());
        }
        if (pkg.getStatus() == null) {
            pkg.setStatus(PackageStatus.PENDING);
        }
        return toResponse(packageRepository.save(pkg));
    }

    @Transactional
    public TouristPackageResponse updatePackage(Long id, TouristPackageRequest request) {
        TouristPackage pkg = packageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Package not found"));
        applyRequest(pkg, request);
        return toResponse(packageRepository.save(pkg));
    }

    @Transactional
    public TouristPackageResponse approvePackage(Long id) {
        TouristPackage pkg = packageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Package not found"));
        pkg.setStatus(PackageStatus.APPROVED);
        return toResponse(packageRepository.save(pkg));
    }

    @Transactional
    public TouristPackageResponse rejectPackage(Long id) {
        TouristPackage pkg = packageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Package not found"));
        pkg.setStatus(PackageStatus.REJECTED);
        return toResponse(packageRepository.save(pkg));
    }

    @Transactional
    public void deletePackage(Long id) {
        TouristPackage pkg = packageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Package not found"));

        long activeBookings = packageBookingRepository.countActiveBookings(id);
        if (activeBookings > 0) {
            throw new BadRequestException("Cannot delete package with active bookings");
        }

        packageRepository.delete(pkg);
    }

    private void applyRequest(TouristPackage pkg, TouristPackageRequest request) {
        if (request.getName() != null) {
            pkg.setName(request.getName());
        }
        if (request.getDescription() != null) {
            pkg.setDescription(request.getDescription());
        }
        if (request.getDestination() != null) {
            pkg.setDestination(request.getDestination());
        }
        if (request.getDurationDays() > 0) {
            pkg.setDurationDays(request.getDurationDays());
        }
        if (request.getPricePerPerson() != null) {
            pkg.setPricePerPerson(request.getPricePerPerson());
        }
        if (request.getMaxParticipants() > 0) {
            pkg.setMaxParticipants(request.getMaxParticipants());
        }
        if (request.getAvailableSpots() >= 0) {
            pkg.setAvailableSpots(request.getAvailableSpots());
        }
        if (request.getStartDate() != null) {
            pkg.setStartDate(request.getStartDate());
        }
        if (request.getStatus() != null) {
            pkg.setStatus(request.getStatus());
        }
    }

    private TouristPackageResponse toResponse(TouristPackage pkg) {
        TouristPackageResponse response = new TouristPackageResponse();
        response.setId(pkg.getId());
        response.setName(pkg.getName());
        response.setDescription(pkg.getDescription());
        response.setDestination(pkg.getDestination());
        response.setDurationDays(pkg.getDurationDays());
        response.setPricePerPerson(pkg.getPricePerPerson());
        response.setMaxParticipants(pkg.getMaxParticipants());
        response.setAvailableSpots(pkg.getAvailableSpots());
        response.setStartDate(pkg.getStartDate());
        response.setStatus(pkg.getStatus());
        return response;
    }
}
