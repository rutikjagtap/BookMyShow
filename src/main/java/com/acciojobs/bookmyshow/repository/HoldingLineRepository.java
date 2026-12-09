package com.acciojobs.bookmyshow.repository;

import com.acciojobs.bookmyshow.HoldLineId;
import com.acciojobs.bookmyshow.entity.HoldLine;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HoldingLineRepository extends JpaRepository<HoldLine, HoldLineId> {

    @EntityGraph(attributePaths = {"showSeat", "showSeat.physicalSeat"})
    List<HoldLine> findByIdRefAndBookingCustomerIdOrderByIdSeatIdAsc(String ref, long customerId);
}
