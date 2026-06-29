package com.wipro.etr.service;

import java.util.ArrayList;

import com.wipro.etr.entity.Booking;
import com.wipro.etr.entity.Event;
import com.wipro.etr.entity.User;
import com.wipro.etr.util.BookingNotFoundException;
import com.wipro.etr.util.EventNotFoundException;
import com.wipro.etr.util.InvalidUserException;

public class BookingService {

    private ArrayList<User> users;
    private ArrayList<Event> events;
    private ArrayList<Booking> bookings;

    public BookingService(ArrayList<User> users, ArrayList<Event> events, ArrayList<Booking> bookings) {
        this.users = users;
        this.events = events;
        this.bookings = bookings;
    }

    public boolean validateUser(String userId) throws InvalidUserException {

        for (User user : users) {
            if (user.getUserId().equals(userId)) {
                return true;
            }
        }

        throw new InvalidUserException();
    }

    public boolean findEvent(String eventId) throws EventNotFoundException {

        for (Event event : events) {
            if (event.getEventId().equals(eventId)) {
                return true;
            }
        }

        throw new EventNotFoundException();
    }

    public Booking bookTicket(String userId, String eventId, int seats) throws Exception {

        validateUser(userId);
        findEvent(eventId);

        Event selectedEvent = null;

        for (Event event : events) {
            if (event.getEventId().equals(eventId)) {
                selectedEvent = event;
                break;
            }
        }

        if (selectedEvent == null) {
            throw new EventNotFoundException();
        }

        if (selectedEvent.getAvailableSeats() < seats) {
            throw new Exception("Insufficient seats available.");
        }
        double totalFare = seats * selectedEvent.getTicketPrice();

        String bookingId = "b"+(bookings.size() + 1);

        Booking booking = new Booking(
                bookingId,
                userId,
                eventId,
                seats,
                totalFare
        );

        bookings.add(booking);

        return booking;
    }
    public double calculateFare(Event event, int seats) {
        return event.getTicketPrice() * seats;
    }
    public void cancelBooking(String bookingId) throws BookingNotFoundException {

        Booking booking = null;

        for (Booking b : bookings) {
            if (b.getBookingId().equals(bookingId)) {
                booking = b;
                break;
            }
        }

        if (booking == null) {
            throw new BookingNotFoundException();
        }

        for (Event event : events) {
            if (event.getEventId().equals(booking.getEventId())) {

                event.setAvailableSeats(
                        event.getAvailableSeats() + booking.getSeatsBooked());

                break;
            }
        }

        bookings.remove(booking);

        System.out.println("Booking cancelled successfully.");
    }

    public void printUserBookings(String userId) {

        boolean found = false;

        for (Booking booking : bookings) {

            if (booking.getUserId().equals(userId)) {

                found = true;

                Event eventDetails = null;

                for (Event event : events) {

                    if (event.getEventId().equals(booking.getEventId())) {
                        eventDetails = event;
                        break;
                    }
                }
                System.out.println("Booking ID   : " + booking.getBookingId());

                if (eventDetails != null) {
                    System.out.println("Event ID     : " + eventDetails.getEventId());
                    System.out.println("Event Name   : " + eventDetails.getEventName());
                    System.out.println("Event Date   : " + eventDetails.getEventDate());
                }

                System.out.println("Seats Booked : " + booking.getSeatsBooked());
                System.out.println("Total Fare   : " + booking.getTotalFare());
 
            }
        }

        if (!found) {
            System.out.println("No bookings found for User ID: " + userId);
        }
    }

    public ArrayList<Booking> getBookings() {
        return bookings;
    }
}