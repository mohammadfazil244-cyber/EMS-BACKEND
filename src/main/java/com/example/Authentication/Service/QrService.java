package com.example.Authentication.Service;

import com.example.Authentication.Repository.QrRepository;
import com.example.Authentication.models.AttendenceStatus;
import com.example.Authentication.models.Qr;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service

public class QrService {
    @Autowired
    private QrRepository qrRepository;


    public Qr StoreId(Qr qr) {

        String email = qr.getEmail();
        LocalDate date = LocalDate.now();

        List<Qr> existing =
                qrRepository.findByEmailAndLocalDate(email, date);

        // FIRST SCAN → IN
        if (existing.isEmpty()) {
            qr.setCheckin(LocalTime.now());
            qr.setCheckout(null);
            qr.setAttendencestatus(AttendenceStatus.IN);
            return qrRepository.save(qr);
        }

        System.out.println("EXISTING SIZE = " + existing.size());
        System.out.println("FIRST SCAN");

        Qr attendance = existing.get(0);

        // SECOND SCAN → OUT
        if(attendance.getCheckout() == null){

            if(attendance.getCheckin()
                    .plusSeconds(30)
                    .isAfter(LocalTime.now())){

                return attendance;
            }

            attendance.setCheckout(LocalTime.now());

            attendance.setAttendencestatus(
                    AttendenceStatus.OUT
            );

            return qrRepository.save(attendance);
        }

        System.out.println("SECOND SCAN");

        return attendance;
    }

}
