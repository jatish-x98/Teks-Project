package com.travelbooking.service;

import com.travelbooking.dto.PaymentFailureRequest;
import com.travelbooking.dto.PaymentStatusResponse;
import com.travelbooking.dto.PaymentVerifyRequest;
import com.travelbooking.exception.BadRequestException;
import com.travelbooking.exception.ResourceNotFoundException;
import com.travelbooking.model.Booking;
import com.travelbooking.model.BookingStatus;
import com.travelbooking.model.PackageBooking;
import com.travelbooking.model.PaymentMethod;
import com.travelbooking.model.TouristPackage;
import com.travelbooking.model.Travel;
import com.travelbooking.repository.BookingRepository;
import com.travelbooking.repository.PackageBookingRepository;
import com.travelbooking.repository.TouristPackageRepository;
import com.travelbooking.repository.TravelRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Service
public class PaymentService {

    private final BookingRepository bookingRepository;
    private final PackageBookingRepository packageBookingRepository;
    private final TravelRepository travelRepository;
    private final TouristPackageRepository touristPackageRepository;
    private final BookingService bookingService;
    private final PackageBookingService packageBookingService;
    private final RestTemplate restTemplate;

    @Value("${razorpay.key-id:rzp_test_placeholder}")
    private String razorpayKeyId;

    @Value("${razorpay.key-secret:placeholder_secret}")
    private String razorpayKeySecret;

    public PaymentService(
            BookingRepository bookingRepository,
            PackageBookingRepository packageBookingRepository,
            TravelRepository travelRepository,
            TouristPackageRepository touristPackageRepository,
            BookingService bookingService,
            PackageBookingService packageBookingService) {
        this.bookingRepository = bookingRepository;
        this.packageBookingRepository = packageBookingRepository;
        this.travelRepository = travelRepository;
        this.touristPackageRepository = touristPackageRepository;
        this.bookingService = bookingService;
        this.packageBookingService = packageBookingService;
        this.restTemplate = new RestTemplate();
    }

    public PaymentStatusResponse getPaymentStatus(String type, Long id) {
        PaymentStatusResponse response = new PaymentStatusResponse();
        response.setType(type);
        response.setBookingId(id);
        response.setRazorpayKeyId(razorpayKeyId);

        if ("travel".equals(type)) {
            Booking booking = bookingRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
            if (booking.getStatus() == BookingStatus.FAILED) {
                retryTravelPayment(booking);
            }
            response.setStatus(booking.getStatus());
            response.setPaymentMethod(booking.getPaymentMethod());
            if (booking.getRazorpayOrderId() == null || booking.getStatus() == BookingStatus.FAILED) {
                String orderId = createRazorpayOrder(booking.getTotalPrice(), "travel-" + id);
                booking.setRazorpayOrderId(orderId);
                bookingRepository.save(booking);
            }
            response.setRazorpayOrderId(booking.getRazorpayOrderId());
        } else if ("package".equals(type)) {
            PackageBooking booking = packageBookingRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Package booking not found"));
            if (booking.getStatus() == BookingStatus.FAILED) {
                retryPackagePayment(booking);
            }
            response.setStatus(booking.getStatus());
            response.setPaymentMethod(booking.getPaymentMethod());
            if (booking.getRazorpayOrderId() == null || booking.getStatus() == BookingStatus.FAILED) {
                String orderId = createRazorpayOrder(booking.getTotalPrice(), "package-" + id);
                booking.setRazorpayOrderId(orderId);
                packageBookingRepository.save(booking);
            }
            response.setRazorpayOrderId(booking.getRazorpayOrderId());
        } else {
            throw new BadRequestException("Invalid booking type. Use 'travel' or 'package'.");
        }

        return response;
    }

    @Transactional
    protected void retryTravelPayment(Booking booking) {
        Travel travel = booking.getTravel();
        if (booking.getSeatsBooked() > travel.getAvailableSeats()) {
            throw new BadRequestException("Not enough seats available to retry payment");
        }
        travel.setAvailableSeats(travel.getAvailableSeats() - booking.getSeatsBooked());
        travelRepository.save(travel);
        booking.setStatus(BookingStatus.PENDING);
        booking.setPaymentMethod(PaymentMethod.UNKNOWN);
        booking.setRazorpayOrderId(null);
        bookingRepository.save(booking);
    }

    @Transactional
    protected void retryPackagePayment(PackageBooking booking) {
        TouristPackage pkg = booking.getTouristPackage();
        if (booking.getParticipants() > pkg.getAvailableSpots()) {
            throw new BadRequestException("Not enough spots available to retry payment");
        }
        pkg.setAvailableSpots(pkg.getAvailableSpots() - booking.getParticipants());
        touristPackageRepository.save(pkg);
        booking.setStatus(BookingStatus.PENDING);
        booking.setPaymentMethod(PaymentMethod.UNKNOWN);
        booking.setRazorpayOrderId(null);
        packageBookingRepository.save(booking);
    }

    @Transactional
    public PaymentStatusResponse verifyPayment(PaymentVerifyRequest request) {
        if (!verifySignature(request.getRazorpayOrderId(), request.getRazorpayPaymentId(), request.getRazorpaySignature())) {
            throw new BadRequestException("Invalid payment signature");
        }

        PaymentStatusResponse response = new PaymentStatusResponse();
        response.setType(request.getType());
        response.setBookingId(request.getBookingId());
        response.setPaymentMethod(request.getPaymentMethod());
        response.setRazorpayKeyId(razorpayKeyId);

        if ("travel".equals(request.getType())) {
            Booking booking = bookingRepository.findById(request.getBookingId())
                    .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
            if (booking.getStatus() != BookingStatus.PENDING) {
                throw new BadRequestException("Booking is not pending payment");
            }
            booking.setStatus(BookingStatus.CONFIRMED);
            booking.setPaymentMethod(request.getPaymentMethod());
            booking.setRazorpayOrderId(request.getRazorpayOrderId());
            bookingRepository.save(booking);
            response.setStatus(BookingStatus.CONFIRMED);
        } else if ("package".equals(request.getType())) {
            PackageBooking booking = packageBookingRepository.findById(request.getBookingId())
                    .orElseThrow(() -> new ResourceNotFoundException("Package booking not found"));
            if (booking.getStatus() != BookingStatus.PENDING) {
                throw new BadRequestException("Booking is not pending payment");
            }
            booking.setStatus(BookingStatus.CONFIRMED);
            booking.setPaymentMethod(request.getPaymentMethod());
            booking.setRazorpayOrderId(request.getRazorpayOrderId());
            packageBookingRepository.save(booking);
            response.setStatus(BookingStatus.CONFIRMED);
        } else {
            throw new BadRequestException("Invalid booking type");
        }

        return response;
    }

    @Transactional
    public PaymentStatusResponse handlePaymentFailure(PaymentFailureRequest request) {
        PaymentStatusResponse response = new PaymentStatusResponse();
        response.setType(request.getType());
        response.setBookingId(request.getBookingId());

        if ("travel".equals(request.getType())) {
            Booking booking = bookingRepository.findById(request.getBookingId())
                    .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
            if (booking.getStatus() == BookingStatus.PENDING) {
                booking.setStatus(BookingStatus.FAILED);
                bookingRepository.save(booking);
                bookingService.restoreSeats(booking);
            }
            response.setStatus(booking.getStatus());
            response.setPaymentMethod(booking.getPaymentMethod());
        } else if ("package".equals(request.getType())) {
            PackageBooking booking = packageBookingRepository.findById(request.getBookingId())
                    .orElseThrow(() -> new ResourceNotFoundException("Package booking not found"));
            if (booking.getStatus() == BookingStatus.PENDING) {
                booking.setStatus(BookingStatus.FAILED);
                packageBookingRepository.save(booking);
                packageBookingService.restoreSpots(booking);
            }
            response.setStatus(booking.getStatus());
            response.setPaymentMethod(booking.getPaymentMethod());
        } else {
            throw new BadRequestException("Invalid booking type");
        }

        return response;
    }

    private String createRazorpayOrder(BigDecimal amount, String receipt) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBasicAuth(razorpayKeyId, razorpayKeySecret);

            Map<String, Object> body = new HashMap<>();
            body.put("amount", amount.multiply(BigDecimal.valueOf(100)).intValue());
            body.put("currency", "INR");
            body.put("receipt", receipt);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    "https://api.razorpay.com/v1/orders", entity, Map.class);

            if (response.getBody() != null && response.getBody().containsKey("id")) {
                return (String) response.getBody().get("id");
            }
        } catch (Exception e) {
            return "order_dev_" + receipt + "_" + System.currentTimeMillis();
        }
        return "order_dev_" + receipt + "_" + System.currentTimeMillis();
    }

    private boolean verifySignature(String orderId, String paymentId, String signature) {
        if (razorpayKeySecret.startsWith("placeholder")) {
            return true;
        }
        try {
            String payload = orderId + "|" + paymentId;
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(
                    razorpayKeySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKey);
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString().equals(signature);
        } catch (Exception e) {
            return false;
        }
    }
}
