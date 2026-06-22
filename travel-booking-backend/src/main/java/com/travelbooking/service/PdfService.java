package com.travelbooking.service;

import com.travelbooking.model.Booking;
import com.travelbooking.model.PackageBooking;
import com.travelbooking.model.TouristPackage;
import com.travelbooking.model.Travel;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class PdfService {

    public byte[] generateBookingPdf(Booking booking) throws IOException {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage();
            doc.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 18);
                cs.newLineAtOffset(50, 750);
                cs.showText("Booking Ticket");
                cs.endText();

                Travel travel = booking.getTravel();

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 12);
                cs.newLineAtOffset(50, 720);
                cs.showText("Booking ID: " + booking.getId());
                cs.newLineAtOffset(0, -15);
                cs.showText("User: " + booking.getUser().getUsername());
                cs.newLineAtOffset(0, -15);
                cs.showText("Email: " + booking.getUser().getEmail());
                cs.newLineAtOffset(0, -15);
                cs.showText("From: " + travel.getSource() + "  To: " + travel.getDestination());

                cs.newLineAtOffset(0, -15);
                cs.showText("Travel Date: " + travel.getTravelDate());
                cs.newLineAtOffset(0, -15);
                cs.showText("Seats: " + booking.getSeatsBooked());
                cs.newLineAtOffset(0, -15);
                cs.showText("Total: " + booking.getTotalPrice());
                cs.endText();
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.save(out);
            return out.toByteArray();
        }
    }

    public byte[] generatePackageBookingPdf(PackageBooking booking) throws IOException {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage();
            doc.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 18);
                cs.newLineAtOffset(50, 750);
                cs.showText("Package Booking Ticket");
                cs.endText();

                TouristPackage pkg = booking.getTouristPackage();

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 12);
                cs.newLineAtOffset(50, 720);
                cs.showText("Booking ID: " + booking.getId());
                cs.newLineAtOffset(0, -15);
                cs.showText("User: " + booking.getUser().getUsername());
                cs.newLineAtOffset(0, -15);
                cs.showText("Email: " + booking.getUser().getEmail());
                cs.newLineAtOffset(0, -15);
                cs.showText("Package: " + pkg.getName());
                cs.newLineAtOffset(0, -15);
                cs.showText("Destination: " + pkg.getDestination());
                cs.newLineAtOffset(0, -15);
                cs.showText("Start Date: " + pkg.getStartDate());
                cs.newLineAtOffset(0, -15);
                cs.showText("Participants: " + booking.getParticipants());
                cs.newLineAtOffset(0, -15);
                cs.showText("Total: " + booking.getTotalPrice());
                cs.endText();
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.save(out);
            return out.toByteArray();
        }
    }
}
