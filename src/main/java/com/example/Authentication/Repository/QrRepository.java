package com.example.Authentication.Repository;

import com.example.Authentication.models.Qr;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface QrRepository extends JpaRepository<Qr, Long> {



    Optional<Qr> findByqrSessionAndEmail(String sessionid , String email);
    List<Qr> findByEmail(String email);
    List<Qr> findByLocalDate(LocalDate date);

    Optional<Qr> findBycheckin(LocalTime checkin);

    List<Qr> findByEmailAndLocalDate(String email,LocalDate date);

    List<Qr> findByLocalDateAndEmail(LocalDate date , String email);
}
