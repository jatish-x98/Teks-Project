package com.travelbooking.config;

import com.travelbooking.model.PackageStatus;
import com.travelbooking.model.Role;
import com.travelbooking.model.ServiceType;
import com.travelbooking.model.TouristPackage;
import com.travelbooking.model.Travel;
import com.travelbooking.model.User;
import com.travelbooking.repository.TouristPackageRepository;
import com.travelbooking.repository.TravelRepository;
import com.travelbooking.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TravelRepository travelRepository;
    private final TouristPackageRepository packageRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository userRepository,
            TravelRepository travelRepository,
            TouristPackageRepository packageRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.travelRepository = travelRepository;
        this.packageRepository = packageRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@travel.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }

        if (travelRepository.count() == 0) {
            createTravel("New York", "Boston", LocalDate.now().plusDays(3), LocalTime.of(8, 0), 50, new BigDecimal("45.00"), ServiceType.TRAIN);
            createTravel("Los Angeles", "San Francisco", LocalDate.now().plusDays(5), LocalTime.of(10, 30), 40, new BigDecimal("55.00"), ServiceType.TRAIN);
            createTravel("Chicago", "Detroit", LocalDate.now().plusDays(7), LocalTime.of(14, 0), 35, new BigDecimal("38.50"), ServiceType.TRAIN);
            createTravel("Miami", "Orlando", LocalDate.now().plusDays(10), LocalTime.of(9, 15), 60, new BigDecimal("32.00"), ServiceType.BUS);
            createTravel("Seattle", "Portland", LocalDate.now().plusDays(14), LocalTime.of(7, 45), 45, new BigDecimal("28.00"), ServiceType.BUS);
            createTravel("Dallas", "Houston", LocalDate.now().plusDays(4), LocalTime.of(11, 0), 55, new BigDecimal("25.00"), ServiceType.BUS);
            createTravel("Philadelphia", "Washington DC", LocalDate.now().plusDays(6), LocalTime.of(16, 30), 48, new BigDecimal("42.00"), ServiceType.TRAIN);
            createTravel("New York", "Los Angeles", LocalDate.now().plusDays(8), LocalTime.of(6, 0), 180, new BigDecimal("189.00"), ServiceType.AIRLINE);
            createTravel("Chicago", "Miami", LocalDate.now().plusDays(9), LocalTime.of(13, 45), 160, new BigDecimal("165.00"), ServiceType.AIRLINE);
            createTravel("San Francisco", "Las Vegas", LocalDate.now().plusDays(11), LocalTime.of(9, 30), 150, new BigDecimal("79.00"), ServiceType.AIRLINE);
        }

        if (packageRepository.count() == 0) {
            createPackage("Goa Beach Escape", "Relax on pristine beaches with water sports and nightlife.", "Goa", 5, new BigDecimal("12999.00"), 20, PackageStatus.APPROVED);
            createPackage("Kerala Backwaters", "Houseboat cruise through serene backwaters and spice plantations.", "Kerala", 7, new BigDecimal("18999.00"), 15, PackageStatus.APPROVED);
            createPackage("Rajasthan Heritage", "Explore forts, palaces, and desert safari in the royal state.", "Rajasthan", 6, new BigDecimal("15999.00"), 25, PackageStatus.PENDING);
        }
    }

    private void createTravel(String source, String destination, LocalDate date,
                              LocalTime time, int seats, BigDecimal price, ServiceType serviceType) {
        Travel travel = new Travel();
        travel.setSource(source);
        travel.setDestination(destination);
        travel.setTravelDate(date);
        travel.setDepartureTime(time);
        travel.setTotalSeats(seats);
        travel.setAvailableSeats(seats);
        travel.setPricePerSeat(price);
        travel.setServiceType(serviceType);
        travelRepository.save(travel);
    }

    private void createPackage(String name, String description, String destination,
                               int durationDays, BigDecimal price, int maxParticipants,
                               PackageStatus status) {
        TouristPackage pkg = new TouristPackage();
        pkg.setName(name);
        pkg.setDescription(description);
        pkg.setDestination(destination);
        pkg.setDurationDays(durationDays);
        pkg.setPricePerPerson(price);
        pkg.setMaxParticipants(maxParticipants);
        pkg.setAvailableSpots(maxParticipants);
        pkg.setStartDate(LocalDate.now().plusDays(30));
        pkg.setStatus(status);
        packageRepository.save(pkg);
    }
}
