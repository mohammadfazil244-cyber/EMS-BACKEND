package com.example.Authentication.Service;

import com.example.Authentication.Repository.AuthRepository;
import com.example.Authentication.models.Auth;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {
    @Autowired

    private AuthRepository authRepository;


    public boolean UserCheck(Auth auth){

        String email = auth.getEmail();

        var UserCheck = authRepository.findByEmail(email);

        return UserCheck.isPresent();




    }

    /*
    public ResponseEntity<?> getUser(Auth auth){
        String email = auth.getEmail();
        var UserCheck = authRepository.findByEmail(email);


        return ResponseEntity.ok(UserCheck);
    }

     */


    public Auth createAuth(Auth auth) {
        return authRepository.save(auth);



    }

    public Optional<Auth> createProfile(Auth auth){

        String email = auth.getEmail();

        return authRepository.findByEmail(email);
    }

}
