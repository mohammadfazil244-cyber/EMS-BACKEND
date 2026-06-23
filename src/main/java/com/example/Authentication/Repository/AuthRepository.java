package com.example.Authentication.Repository;

import com.beust.ah.A;
import com.example.Authentication.models.Auth;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AuthRepository extends JpaRepository<Auth,Long> {

    Optional<Auth> findByEmail(String email);


    Optional<Auth> findByRole(String role);
    List<Auth> findByEmailAndName(String email , String name);
    Auth findTopByOrderByIdDesc();
    Auth findTopByEmployeeidIsNotNullOrderByEmployeeidDesc();



}
