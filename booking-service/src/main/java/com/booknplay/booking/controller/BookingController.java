package com.booknplay.booking.controller;

import com.booknplay.booking.dto.BookingRequest;
import com.booknplay.booking.dto.BookingResponse;
import com.booknplay.booking.dto.BookingSearchCriteria;
import com.booknplay.booking.dto.TurfSearchResult;
import com.booknplay.booking.service.BookingApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    private final BookingApplicationService bookingApplicationService;

    public BookingController(BookingApplicationService bookingApplicationService) {
        this.bookingApplicationService = bookingApplicationService;
    }

    @PostMapping({"/create"})
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingRequest request) {
        return ResponseEntity.ok(bookingApplicationService.createBooking(request));
    }

    @GetMapping("/past")
    public ResponseEntity<List<BookingResponse>> pastBookings(@RequestParam("userId") Long userId) {
        return ResponseEntity.ok(bookingApplicationService.pastBookings(userId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<TurfSearchResult>> searchTurfs(@RequestParam("latitude") double latitude,
                                                              @RequestParam("longitude") double longitude,
                                                              @RequestParam(name = "radiusKm", required = false) Double radiusKm,
                                                              @RequestParam(name = "indoorOnly", required = false) Boolean indoorOnly) {
        BookingSearchCriteria criteria = new BookingSearchCriteria(latitude, longitude,
                radiusKm == null ? 0 : radiusKm,
                indoorOnly != null && indoorOnly);
        return ResponseEntity.ok(bookingApplicationService.searchTurfs(criteria));
    }
}

