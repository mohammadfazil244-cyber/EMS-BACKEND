package com.example.Authentication.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "qr_details")

public class Qr {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;

    private String employeeid;

    private String name;

    @Column(name = "email")
    private String email;

    private String status;

    private LocalDate localDate = LocalDate.now();

    private LocalTime checkin;

    private LocalTime checkout;

    @Column(name = "qr_session")
    private String qrSession;


    @Enumerated(EnumType.STRING)
    private AttendenceStatus Attendencestatus;



}

