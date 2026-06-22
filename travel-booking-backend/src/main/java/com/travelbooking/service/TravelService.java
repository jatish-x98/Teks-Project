package com.travelbooking.service;

import com.travelbooking.dto.TravelRequest;
import com.travelbooking.exception.BadRequestException;
import com.travelbooking.exception.ResourceNotFoundException;
import com.travelbooking.model.Booking;
import com.travelbooking.model.BookingStatus;
import com.travelbooking.model.ServiceType;
import com.travelbooking.model.Travel;
import com.travelbooking.model.TravelStatus;
import com.travelbooking.repository.BookingRepository;
import com.travelbooking.repository.TravelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class TravelService {

    private final TravelRepository travelRepository;
    private final BookingRepository bookingRepository;

    public TravelService(TravelRepository travelRepository, BookingRepository bookingRepository) {
        this.travelRepository = travelRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<Travel> getAvailableTravels(String source, String destination, LocalDate date, LocalDate endDate, ServiceType serviceType) {
        return travelRepository.searchAvailableTravels(
                source != null && !source.isBlank() ? source : null,
                destination != null && !destination.isBlank() ? destination : null,
                serviceType,
                date,
                endDate,
                TravelStatus.ACTIVE);
    }

    public Travel getTravelById(Long id) {
        return travelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Travel not found with id: " + id));
    }

    @Transactional
    public Travel createTravel(TravelRequest request) {
        Travel travel = new Travel();
        mapRequestToTravel(request, travel);
        travel.setAvailableSeats(request.getTotalSeats());
        return travelRepository.save(travel);
    }

    @Transactional
    public Travel updateTravel(Long id, TravelRequest request) {
        Travel travel = getTravelById(id);
        int bookedSeats = travel.getTotalSeats() - travel.getAvailableSeats();
        mapRequestToTravel(request, travel);
        if (request.getTotalSeats() < bookedSeats) {
            throw new BadRequestException("Total seats cannot be less than already booked seats");
        }
        travel.setAvailableSeats(request.getTotalSeats() - bookedSeats);
        return travelRepository.save(travel);
    }

    @Transactional
    public void deleteTravel(Long id) {
        if (!travelRepository.existsById(id)) {
            throw new ResourceNotFoundException("Travel not found with id: " + id);
        }

        long activeBookingCount = bookingRepository.countActiveBookings(id, BookingStatus.CANCELLED);
        if (activeBookingCount > 0) {
            throw new BadRequestException("Cannot delete travel with active bookings. Cancel active bookings or cancel the travel first.");
        }

        bookingRepository.deleteByTravelId(id);
        travelRepository.deleteById(id);
    }

    @Transactional
    public Travel cancelTravel(Long id) {
        Travel travel = getTravelById(id);
        if (travel.getStatus() == TravelStatus.CANCELLED) {
            throw new BadRequestException("Travel is already cancelled");
        }

        travel.setStatus(TravelStatus.CANCELLED);
        travel.setAvailableSeats(0);
        travelRepository.save(travel);

        List<Booking> bookings = bookingRepository.findByTravelId(travel.getId());
        for (Booking booking : bookings) {
            if (booking.getStatus() != BookingStatus.CANCELLED) {
                booking.setStatus(BookingStatus.CANCELLED);
            }
        }
        bookingRepository.saveAll(bookings);
        return travel;
    }

    public List<Travel> getAllTravels() {
        return travelRepository.findAll();
    }

    private void mapRequestToTravel(TravelRequest request, Travel travel) {
        travel.setSource(request.getSource());
        travel.setDestination(request.getDestination());
        travel.setTravelDate(request.getTravelDate());
        travel.setDepartureTime(request.getDepartureTime());
        travel.setTotalSeats(request.getTotalSeats());
        travel.setPricePerSeat(request.getPricePerSeat());
        travel.setServiceType(request.getServiceType());
    }
}
