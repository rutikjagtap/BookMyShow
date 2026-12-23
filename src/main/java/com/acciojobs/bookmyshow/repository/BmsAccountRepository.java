package com.acciojobs.bookmyshow.repository;

import com.acciojobs.bookmyshow.entity.Bmsaccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BmsAccountRepository extends JpaRepository<Bmsaccount, Long> {
}
