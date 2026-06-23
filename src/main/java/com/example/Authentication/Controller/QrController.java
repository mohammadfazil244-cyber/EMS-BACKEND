package com.example.Authentication.Controller;

import com.example.Authentication.GenerateQr;
import com.example.Authentication.Repository.*;
import com.example.Authentication.Service.QrService;
import com.example.Authentication.models.AttendenceStatus;
import com.example.Authentication.models.Auth;
import com.example.Authentication.models.Qr;
import com.example.Authentication.models.session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/Generate")


public class QrController {
    @Autowired
    private QrService qrService;
    @Autowired
    private GenerateQr generateQr;

    @Autowired
    private QrRepository qrRepository;

    @Autowired
    private AuthRepository authRepository;

    @Autowired
    private SessionRepository sessionRepository;






    @PostMapping("/Qr")



    public ResponseEntity<byte[]> GenerateQr() throws Exception {

        //GENERATION AND STORAGE OF SESSION ID
        Qr qr = new Qr();
        session sesId = new session();
        String sessionId = UUID.randomUUID().toString();
        sesId.setSessionid(sessionId);

        //SET CREATED AT

        sesId.setCreatedAt(LocalDateTime.now());

        //SET EXPIRY AT

        sesId.setExpiryAt(LocalDateTime.now().plusMinutes(60));

        sessionRepository.save(sesId);


        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String Qemail = auth.getName();
        qr.setEmail(Qemail);



        //GENERATION OF QR IMAGE
        String qrData = "http://localhost:5173/view-attendence/" + sessionId;


        byte[] qrImage = generateQr.generateQRCode(qrData);

        return
                ResponseEntity.ok()
                        .header("sessionId" , sessionId)
                        .body(qrImage);



    }

    @GetMapping("/scan/{sessionId}")
    public ResponseEntity<?> scan(@PathVariable("sessionId") String sessionid) {


        // 1. Validate session
        Optional<session> existingId = sessionRepository.findBySessionid(sessionid);

        if (existingId.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("INVALID SESSION");
        }

        session ses = existingId.get();

        // Optional but IMPORTANT: expiry check
        if (ses.getExpiryAt().isBefore(LocalDateTime.now())) {
            return ResponseEntity
                    .status(HttpStatus.GONE)
                    .body("SESSION EXPIRED");
        }

        // 2. Get logged-in user
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();


        // 3. Check duplicate attendance
        Optional<Auth> existingAttendance =
                authRepository.findByEmail(email);

        if (existingAttendance.isPresent()) {
            // 4. Create ONLY ONCE

            Auth Details = existingAttendance.get();




            Qr qr = new Qr();


            qr.setQrSession(sessionid);
            qr.setEmployeeid(Details.getEmployeeid());
            qr.setName(Details.getName());
            qr.setEmail(Details.getEmail());
            qr.setStatus("PRESENT");



            // 5. Save
            Qr saved = qrService.StoreId(qr);

            System.out.println("SCAN HIT TIME: " + System.currentTimeMillis());


            return ResponseEntity.ok(saved);

        }


        return new ResponseEntity<>("QR SCANNED" , HttpStatus.CREATED);
    }


    @GetMapping("/GetAttendence")
    public List<Qr> get(){

        return qrRepository.findAll();
    }

















}
