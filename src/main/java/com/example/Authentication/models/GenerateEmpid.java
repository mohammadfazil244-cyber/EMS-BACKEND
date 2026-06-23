package com.example.Authentication.models;


import com.example.Authentication.Repository.AuthRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Component
public class GenerateEmpid {

    @Autowired
    private AuthRepository authRepository;

    public String getid(){
        Auth lastUser = authRepository.findTopByEmployeeidIsNotNullOrderByEmployeeidDesc();

        int nextNumber = 1;

        if (lastUser != null && lastUser.getEmployeeid() != null) {
            nextNumber = Integer.parseInt(lastUser.getEmployeeid()) + 1;
            System.out.println(lastUser.getEmployeeid());
        }

        return String.format("%02d", nextNumber);
    }






}
