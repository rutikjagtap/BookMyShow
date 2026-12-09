package com.acciojobs.bookmyshow.Service;

import com.acciojobs.bookmyshow.entity.*;
import com.acciojobs.bookmyshow.exception.BmsConflict;
import com.acciojobs.bookmyshow.exception.BmsMissing;
import com.acciojobs.bookmyshow.model.HoldTypes;
import com.acciojobs.bookmyshow.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.READ_COMMITTED)
public class SeatHoldService {

    private final BmsShowSeatRepository seats;
    private final HoldBookingRepository bookings;
    private final HoldingLineRepository lines;
    private final HoldClaimRepository claims;
    private final BmsCustomerRepository customers;

    public HoldTypes.View hold(long showId, HoldTypes.Input input){

        if(!customers.existsById(input.customerId())){
            throw new BmsMissing("Customer not found");
        }

        // unique and sorted seats to avoid database level deadlocks
        TreeSet<Long> sortedIds = new TreeSet<>(input.showSeatId());

        if(sortedIds.size() != input.showSeatId().size()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose unique seats !");
        }

        List<HoldTypes.SeatPrice> selected = new ArrayList<>();
        long total = 0;

        for (long seatId : sortedIds){
            BmsShowSeat seat = seats.findForUpdate(showId, seatId)
                    .orElseThrow(() -> new BmsMissing("Show seat not found"));
            int price = seat.getPriceRupees();
            selected.add(new HoldTypes.SeatPrice(seatId, price));
            total += price;
        }

        // cheak for future shows for given show id
        if(bookings.countFutureShows(showId) == 0){
            throw new BmsConflict("This show has started");
        }
//
        long now = bookings.currentTimeMillis();
        long expiresAt = now + 300_000L;
        String ref = UUID.randomUUID().toString();

        bookings.saveAndFlush(new HoldBooking(ref, input.customerId(), showId, "HELD", expiresAt, now));

        for (HoldTypes.SeatPrice seat: selected){

            long seatId = seat.showseatIds();

            // delete expired claim for given update
            claims.deleteExpired(seatId, now);

            if(claims.findForUpdate(seatId).isPresent()){
                throw new BmsConflict("Seat is already held or booked");
            }

            lines.save(new HoldLine(new HoldLineId(ref, seatId), seat.priceRupess()));
            claims.save(new HoldClaim(seatId, ref, expiresAt));

        }

        return new HoldTypes.View(ref, showId, new ArrayList<>(sortedIds), total, expiresAt);

    }
    public HoldTypes.BookingActionView confirm(String ref, long customerId){
        if(!bookings.existsByRefAndCustomerId(ref, customerId)){
            throw new BmsConflict("Seat is already held or booked!");
        }

        HoldBooking booking = bookings.findByRef(ref).orElseThrow(() -> new BmsMissing("Booking not found!"));
        List<HoldClaim> bookingClaims = claims.findByRef(ref);
        if (bookingClaims.isEmpty()){
            throw new BmsMissing("Claim not found!");
        }
        TreeSet<Long> seatIds = new TreeSet<>();
        for (HoldClaim claim : bookingClaims){
            seatIds.add(claim.getSeatId());
        }
        long showId = booking.getShowId();
        for (long seatId : seatIds){
            seats.findForUpdate(showId, seatId).orElseThrow(() ->new BmsMissing("Booking not found!"));
        }

        if("CONFIRMED".equals(booking.getState())){
            return new HoldTypes.BookingActionView(ref,new ArrayList<>(seatIds),"CONFIRMED");
        }
        if(!"HELD".equals(booking.getState())){
            throw new BmsConflict("Seat is already held or booked!");
        }
        if(bookings.countFutureShows(showId) == 0){
            throw new BmsConflict("This booking cannot be done. Show already started or hold is inactive");
        }
        for (long seatId : seatIds){
            if(claims.confirmActiveClaim(seatId,ref) == 0){
                throw new BmsConflict("This booking cannot be done. Show already started or hold is inactive");
            }
        }
        booking.markconfirmed();
        return new HoldTypes.BookingActionView(ref,new ArrayList<>(seatIds),"CONFIRMED");
    }

    public HoldTypes.cancellationView cancel(String ref, long customerId){
        if(!bookings.existsByRefAndCustomerId(ref, customerId)){
            throw new BmsConflict("Seat is already held or booked!");
        }

        HoldBooking booking = bookings.findByRef(ref).orElseThrow(() -> new BmsMissing("Booking not found!"));
        List<HoldClaim> bookingClaims = claims.findByRef(ref);
        if (bookingClaims.isEmpty()){
            throw new BmsMissing("Claim not found!");
        }
        TreeSet<Long> seatIds = new TreeSet<>();
        for (HoldClaim claim : bookingClaims){
            seatIds.add(claim.getSeatId());
        }
        long showId = booking.getShowId();
        for (long seatId : seatIds){
            seats.findForUpdate(showId, seatId).orElseThrow(() ->new BmsMissing("Booking not found!"));
        }

        if("CANCELLED".equals(booking.getState())){
            return new HoldTypes.cancellationView(ref,"CANCELLED");
        }
        if("HELD".equals(booking.getState()) && !"CONFIRMED".equals(booking.getState())){
            throw new BmsConflict("This booking cannot be cancelled!");
        }
        if(bookings.countFutureShows(showId) == 0){
            throw new BmsConflict("this show alrady started!");
        }

        for (long seatId : seatIds){
            claims.deleteBySeatIdAndRef(seatId, ref);
        }
        booking.markcancelled();

        return new HoldTypes.cancellationView(ref,"CANCELLED");
    }
    public List<HoldTypes.BookingListItem> listBookings(long customerId){
        long now = bookings.currentTimeMillis();
        List<HoldTypes.BookingListItem> result = new ArrayList<>();

        for(HoldBooking booking : bookings.findByCustomerIdOrderByCreatedAtDesc(customerId)){
            result.add(new HoldTypes.BookingListItem(booking.getRef(), booking.getShowId(), bookingState(booking, now), booking.getCreatedAt()));
        }
        return result;
    }

    private String bookingState(HoldBooking booking, long now){
        if("HELD".equals(booking.getState()) && booking.getExpiresAt()<= now){
            return "EXPIRED";
        }
        return booking.getState();
    }

    public HoldTypes.BookingView details(String ref, long customerId){
        HoldBooking booking = bookings.findByRefAndCustomerId(ref,customerId).orElseThrow(()  -> new BmsMissing("Booking not found!"));

        String state = bookingState(booking, bookings.currentTimeMillis());

        List<HoldTypes.BookingSeaatView> seatViews = new ArrayList<>();
        long total = 0;
        for(HoldLine line : lines.findByIdRefAndBookingCustomerIdOrderByIdSeatIdAsc(ref,customerId)){
            seatViews.add(new HoldTypes.BookingSeaatView(
                    line.getShowSeat().getId(),
                    line.getShowSeat().getPhysicalSeat().getLabel(),
                    line.getPrice()));
            total+=line.getPrice();
        }
        return new HoldTypes.BookingView(ref, booking.getShowId(), state, booking.getExpiresAt(), seatViews,total);
    }

}