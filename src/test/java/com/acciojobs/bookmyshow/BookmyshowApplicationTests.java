package com.acciojobs.bookmyshow;

import com.acciojobs.bookmyshow.repository.HoldingLineRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class BookmyshowApplicationTests {

	@Autowired
	private HoldingLineRepository holdingLines;

	@Test
	void contextLoads() {
	}

	@Test
	void queriesBookingLinesUsingTheMappedSchemaColumns() {
		holdingLines.findByIdRefAndBookingCustomerIdOrderByIdSeatIdAsc("missing-booking", -1L);
	}

}
