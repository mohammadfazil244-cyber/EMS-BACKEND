package com.example.Authentication.Repository;

import com.example.Authentication.models.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task,Long > {


    List<Task> findByEmailAndEmployee(String email , String employee);

    List<Task> findByDate(LocalDate date);

    //List<Task> findByemployeeid(Long employeeid);

    @Transactional
    int deleteByEmployeeid(String employeeid);

    @Transactional
    Optional<Task> findByEmployeeid(String employeeid);

    List<Task> findByDateAndEmail(LocalDate date , String email);
}

