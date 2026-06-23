package com.example.Authentication.models;



import com.example.Authentication.models.Qr;
import com.example.Authentication.models.Task;
import lombok.Data;

import java.util.List;

@Data
public class AttendenceResponse {

    private List<Qr> qrData;
    private List<Task> taskData;
}
