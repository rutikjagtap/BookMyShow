package com.acciojobs.bookmyshow.repository;

import com.acciojobs.bookmyshow.entity.BmsSeat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BmsTheatreSeatRepository extends JpaRepository<BmsSeat, Long> {
    List<BmsSeat> findByTheatreIdOrderByLabelAsc(long theatreId);
}
