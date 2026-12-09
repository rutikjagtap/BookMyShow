package com.acciojobs.bookmyshow.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name ="bms_theatre")
@Getter
@NoArgsConstructor
public class Bmstheatre {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false,length = 100)
    private String name;
    @Column(nullable = false,length = 100)
    private String city;

    public Bmstheatre(String name, String city) {
        this.name = name;
        this.city = city;
    }
}
