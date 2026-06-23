package com.example.Authentication.Repository;

import com.example.Authentication.models.Qr;
import com.example.Authentication.models.session;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;



public interface SessionRepository extends JpaRepository<session, Long> {
    Optional<session> findBySessionid(String sessionid);


}
