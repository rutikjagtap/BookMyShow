package com.acciojobs.bookmyshow.entity;

import com.acciojobs.bookmyshow.enums.Status;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name ="bms_show_seat")
@Getter
@NoArgsConstructor
public class BmsShowSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "show_id" , nullable = false)
    private BmsShow show;

    @ManyToOne
    @JoinColumn(name ="physical_seat_id",nullable = false)
    private BmsSeat physicalSeat;

    @Column(name ="price_rupees", nullable = false)
    private int priceRupees;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private Status status;

    public BmsShowSeat(BmsShow show, BmsSeat physicalSeat, int priceRupees, Status status) {
        this.show = show;
        this.physicalSeat = physicalSeat;
        this.priceRupees = priceRupees;
        this.status = status;
    }

    public void hold() {
        this.status = Status.HELD;
    }

    public void releaseHold() {
        if (this.status == Status.HELD) {
            this.status = Status.AVAILABLE;
        }
    }
}
