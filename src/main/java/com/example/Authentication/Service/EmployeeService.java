package com.example.Authentication.Service;

import com.example.Authentication.Repository.QrRepository;
import com.example.Authentication.Repository.TaskRepository;
import com.example.Authentication.models.AttendenceResponse;
import com.example.Authentication.models.Qr;
import com.example.Authentication.models.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmployeeService {

    @Autowired
    private QrRepository qrRepository;

    @Autowired
    private TaskRepository taskRepository;

    public AttendenceResponse getByDate(LocalDate date) {

        List<Qr> qrData =
                qrRepository.findByLocalDate(date);

        List<Task> taskData =
                taskRepository.findByDate(date);

        AttendenceResponse response =
                new AttendenceResponse();

        response.setQrData(qrData);
        response.setTaskData(taskData);

        return response;
    }
}