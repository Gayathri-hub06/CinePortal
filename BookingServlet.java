package com.cineportal.servlet;

import com.cineportal.dao.BookingDAO;
import com.cineportal.model.Booking;
import com.cineportal.model.User;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * BookingServlet - Handles all ticket booking requests.
 * URL: /booking
 * Requires authenticated session (user must be logged in).
 */
@WebServlet("/booking")
public class BookingServlet extends HttpServlet {

    private final BookingDAO bookingDAO = new BookingDAO();

    /**
     * GET /booking — Show booking form or user's booking history
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Authentication check — must be logged in
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login?redirect=booking");
            return;
        }

        String action = request.getParameter("action");

        if ("history".equals(action)) {
            // Show user's booking history
            User user = (User) session.getAttribute("user");
            List<Booking> bookings = bookingDAO.getBookingsByUser(user.getUserId());
            request.setAttribute("bookings", bookings);
            request.getRequestDispatcher("WEB-INF/views/booking-history.jsp").forward(request, response);
        } else {
            // Show booking form
            request.getRequestDispatcher("WEB-INF/views/booking.jsp").forward(request, response);
        }
    }

    /**
     * POST /booking — Process a booking or cancellation request
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Authentication check
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }

        String action = request.getParameter("action");

        if ("book".equals(action)) {
            processBooking(request, response, session);
        } else if ("cancel".equals(action)) {
            cancelBooking(request, response, session);
        }
    }

    /** Processes a new ticket booking */
    private void processBooking(HttpServletRequest request, HttpServletResponse response,
                                HttpSession session) throws IOException, ServletException {

        User user = (User) session.getAttribute("user");

        String showIdParam  = request.getParameter("showId");
        String seatNumber   = request.getParameter("seatNumber");
        String amountParam  = request.getParameter("amount");

        // Validate inputs
        if (showIdParam == null || seatNumber == null || amountParam == null) {
            request.setAttribute("error", "Invalid booking request. Please fill all fields.");
            request.getRequestDispatcher("WEB-INF/views/booking.jsp").forward(request, response);
            return;
        }

        Booking booking = new Booking();
        booking.setUserId(user.getUserId());
        booking.setShowId(Integer.parseInt(showIdParam));
        booking.setSeatNumber(seatNumber.trim().toUpperCase());
        booking.setAmount(Double.parseDouble(amountParam));

        boolean success = bookingDAO.createBooking(booking); // ACID-safe transaction inside

        if (success) {
            session.setAttribute("lastBooking", booking);
            response.sendRedirect("booking?action=history&success=true");
        } else {
            request.setAttribute("error", "Seat already booked! Please choose a different seat.");
            request.getRequestDispatcher("WEB-INF/views/booking.jsp").forward(request, response);
        }
    }

    /** Cancels an existing booking */
    private void cancelBooking(HttpServletRequest request, HttpServletResponse response,
                               HttpSession session) throws IOException {

        User user = (User) session.getAttribute("user");
        int bookingId = Integer.parseInt(request.getParameter("bookingId"));

        bookingDAO.cancelBooking(bookingId, user.getUserId()); // User can only cancel own bookings
        response.sendRedirect("booking?action=history");
    }
}
