package com.travelbooking.service;

import com.travelbooking.dto.PackageBookingRequest;
import com.travelbooking.dto.PackageBookingResponse;
import com.travelbooking.exception.BadRequestException;
import com.travelbooking.exception.ResourceNotFoundException;
import com.travelbooking.model.BookingStatus;
import com.travelbooking.model.PackageBooking;
import com.travelbooking.model.PackageStatus;
import com.travelbooking.model.TouristPackage;
import com.travelbooking.model.User;
import com.travelbooking.repository.PackageBookingRepository;
import com.travelbooking.repository.TouristPackageRepository;
import com.travelbooking.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PackageBookingService {

    private final PackageBookingRepository packageBookingRepository;
    private final TouristPackageRepository packageRepository;
    private final UserRepository userRepository;
    private final PdfService pdfService;
    private final EmailService emailService;

    public PackageBookingService(
            PackageBookingRepository packageBookingRepository,
            TouristPackageRepository packageRepository,
            UserRepository userRepository,
            PdfService pdfService,
            EmailService emailService) {
        this.packageBookingRepository = packageBookingRepository;
        this.packageRepository = packageRepository;
        this.userRepository = userRepository;
        this.pdfService = pdfService;
        this.emailService = emailService;
    }

    @Transactional
    public PackageBookingResponse createBooking(String username, PackageBookingRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        TouristPackage pkg = packageRepository.findById(request.getPackageId())
                .orElseThrow(() -> new ResourceNotFoundException("Package not found"));

        if (pkg.getStatus() != PackageStatus.APPROVED) {
            throw new BadRequestException("Package is not available for booking");
        }

        if (request.getParticipants() > pkg.getAvailableSpots()) {
            throw new BadRequestException(
                    "Only " + pkg.getAvailableSpots() + " spots available for this package");
        }

        pkg.setAvailableSpots(pkg.getAvailableSpots() - request.getParticipants());
        packageRepository.save(pkg);

        PackageBooking booking = new PackageBooking();
        booking.setUser(user);
        booking.setTouristPackage(pkg);
        booking.setParticipants(request.getParticipants());
        booking.setTotalPrice(pkg.getPricePerPerson().multiply(BigDecimal.valueOf(request.getParticipants())));
        booking.setBookingDate(LocalDateTime.now());
        booking.setStatus(BookingStatus.CONFIRMED);

        PackageBooking saved = packageBookingRepository.save(booking);

        try {
            byte[] pdf = pdfService.generatePackageBookingPdf(saved);
            emailService.sendEmailWithAttachment(
                    user.getEmail(),
                    "Your package booking ticket",
                    "Please find attached your package booking ticket.",
                    pdf,
                    "package-ticket-" + saved.getId() + ".pdf"
            );
        } catch (Exception e) {
            System.err.println("Failed to send package booking email: " + e.getMessage());
        }

        return toResponse(saved);
    }

    public List<PackageBookingResponse> getUserBookings(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return packageBookingRepository.findByUserIdOrderByBookingDateDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<PackageBookingResponse> getAllBookings() {
        return packageBookingRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public PackageBooking findById(Long id) {
        return packageBookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Package booking not found"));
    }

    @Transactional
    public PackageBookingResponse cancelBooking(Long bookingId) {
        PackageBooking booking = findById(bookingId);

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Booking is already cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        TouristPackage pkg = booking.getTouristPackage();
        pkg.setAvailableSpots(pkg.getAvailableSpots() + booking.getParticipants());
        packageRepository.save(pkg);

        return toResponse(packageBookingRepository.save(booking));
    }

    @Transactional
    public void deleteBooking(Long bookingId) {
        PackageBooking booking = findById(bookingId);
        TouristPackage pkg = booking.getTouristPackage();

        if (booking.getStatus() != BookingStatus.CANCELLED && booking.getStatus() != BookingStatus.FAILED) {
            pkg.setAvailableSpots(pkg.getAvailableSpots() + booking.getParticipants());
            packageRepository.save(pkg);
        }

        packageBookingRepository.delete(booking);
    }

    @Transactional
    public void restoreSpots(PackageBooking booking) {
        TouristPackage pkg = booking.getTouristPackage();
        pkg.setAvailableSpots(pkg.getAvailableSpots() + booking.getParticipants());
        packageRepository.save(pkg);
    }

    private PackageBookingResponse toResponse(PackageBooking booking) {
        TouristPackage pkg = booking.getTouristPackage();
        PackageBookingResponse response = new PackageBookingResponse();
        response.setId(booking.getId());
        response.setPackageId(pkg.getId());
        response.setPackageName(pkg.getName());
        response.setDestination(pkg.getDestination());
        response.setDurationDays(pkg.getDurationDays());
        response.setStartDate(pkg.getStartDate());
        response.setParticipants(booking.getParticipants());
        response.setTotalPrice(booking.getTotalPrice());
        response.setBookingDate(booking.getBookingDate());
        response.setStatus(booking.getStatus());
        response.setPaymentMethod(booking.getPaymentMethod());
        return response;
    }
}
