package com.travelbooking.service;

import com.travelbooking.dto.BookingRequest;
import com.travelbooking.dto.BookingResponse;
import com.travelbooking.exception.BadRequestException;
import com.travelbooking.exception.ResourceNotFoundException;
import com.travelbooking.model.Booking;
import com.travelbooking.model.BookingStatus;
import com.travelbooking.model.Travel;
import com.travelbooking.model.User;
import com.travelbooking.repository.BookingRepository;
import com.travelbooking.repository.TravelRepository;
import com.travelbooking.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TravelRepository travelRepository;
    private final UserRepository userRepository;
    private final PdfService pdfService;
    private final EmailService emailService;

    public BookingService(
            BookingRepository bookingRepository,
            TravelRepository travelRepository,
            UserRepository userRepository,
            PdfService pdfService,
            EmailService emailService) {
        this.bookingRepository = bookingRepository;
        this.travelRepository = travelRepository;
        this.userRepository = userRepository;
        this.pdfService = pdfService;
        this.emailService = emailService;
    }

    @Transactional
    public BookingResponse createBooking(String username, BookingRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Travel travel = travelRepository.findById(request.getTravelId())
                .orElseThrow(() -> new ResourceNotFoundException("Travel not found"));

        if (request.getSeats() > travel.getAvailableSeats()) {
            throw new BadRequestException(
                    "Only " + travel.getAvailableSeats() + " seats available for this trip");
        }

        travel.setAvailableSeats(travel.getAvailableSeats() - request.getSeats());
        travelRepository.save(travel);

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setTravel(travel);
        booking.setSeatsBooked(request.getSeats());
        booking.setTotalPrice(travel.getPricePerSeat().multiply(BigDecimal.valueOf(request.getSeats())));
        booking.setBookingDate(LocalDateTime.now());
        booking.setStatus(BookingStatus.CONFIRMED);

        Booking saved = bookingRepository.save(booking);

        // generate PDF and email to user (best-effort; do not fail booking on email error)
        try {
            byte[] pdf = pdfService.generateBookingPdf(saved);
            emailService.sendEmailWithAttachment(
                    user.getEmail(),
                    "Your booking ticket",
                    "Please find attached your booking ticket.",
                    pdf,
                    "ticket-" + saved.getId() + ".pdf"
            );
        } catch (Exception e) {
            System.err.println("Failed to send booking email: " + e.getMessage());
        }

        return toResponse(saved);
    }

    public List<BookingResponse> getUserBookings(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return bookingRepository.findByUserIdOrderByBookingDateDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public BookingResponse cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Booking is already cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        Travel travel = booking.getTravel();
        travel.setAvailableSeats(travel.getAvailableSeats() + booking.getSeatsBooked());
        travelRepository.save(travel);
        Booking updated = bookingRepository.save(booking);
        return toResponse(updated);
    }

    @Transactional
    public void deleteBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        Travel travel = booking.getTravel();
        if (booking.getStatus() != BookingStatus.CANCELLED && booking.getStatus() != BookingStatus.FAILED) {
            travel.setAvailableSeats(travel.getAvailableSeats() + booking.getSeatsBooked());
            travelRepository.save(travel);
        }

        bookingRepository.delete(booking);
    }

    @Transactional
    public void restoreSeats(Booking booking) {
        Travel travel = booking.getTravel();
        travel.setAvailableSeats(travel.getAvailableSeats() + booking.getSeatsBooked());
        travelRepository.save(travel);
    }

    private BookingResponse toResponse(Booking booking) {
        Travel travel = booking.getTravel();
        BookingResponse response = new BookingResponse();
        response.setId(booking.getId());
        response.setServiceType(travel.getServiceType());
        response.setSource(travel.getSource());
        response.setDestination(travel.getDestination());
        response.setTravelDate(travel.getTravelDate());
        response.setDepartureTime(travel.getDepartureTime());
        response.setSeatsBooked(booking.getSeatsBooked());
        response.setTotalPrice(booking.getTotalPrice());
        response.setBookingDate(booking.getBookingDate());
        response.setStatus(booking.getStatus());
        response.setPaymentMethod(booking.getPaymentMethod());
        return response;
    }
}
