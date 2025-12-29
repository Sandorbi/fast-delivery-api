package com.deliverypath.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "roads")
@Getter
@Setter
public class Road {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne
    @JoinColumn(nullable = false)
    private City fromCity;

    @ManyToOne
    @JoinColumn(nullable = false)
    private City toCity;

    @Min(0)
    @Column(nullable = false)
    private int travelTimeMinutes;
}
