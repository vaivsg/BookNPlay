package com.booknplay.booking.dto;

public record BookingSearchCriteria(double latitude, double longitude, double radiusKm, boolean indoorOnly) {
}

