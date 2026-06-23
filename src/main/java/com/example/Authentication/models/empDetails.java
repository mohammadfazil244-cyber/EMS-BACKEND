package com.example.Authentication.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Date;


@Data
@NoArgsConstructor
@AllArgsConstructor

public class empDetails {

    private Long id;

    private String employeeid;

    private String name;

    private String email;

    private String status;

    private String role;

    private String task;

    private String completedStatus;

    private String remarks;

    private LocalDate localDate = LocalDate.now();



}
