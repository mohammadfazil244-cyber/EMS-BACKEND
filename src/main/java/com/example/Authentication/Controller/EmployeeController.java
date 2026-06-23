package com.example.Authentication.Controller;

import com.example.Authentication.Repository.AuthRepository;
import com.example.Authentication.Repository.QrRepository;
import com.example.Authentication.Repository.TaskRepository;
import com.example.Authentication.Service.EmployeeService;
import com.example.Authentication.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/Employee")
public class EmployeeController {

    @Autowired
    private QrRepository qrRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;


    @Autowired
    private AuthRepository authRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private EmployeeService employeeService;

    @GetMapping("/Details")
    public List<empDetails> getEmployee() {


        List<Auth> users = authRepository.findAll();
        List<empDetails> result = new ArrayList<>();

        for (Auth user : users) {

            if ("USER".equals(user.getRole())) {

                empDetails response = new empDetails();

                response.setEmployeeid(user.getEmployeeid());
                response.setName(user.getName());
                response.setEmail(user.getEmail());
                response.setRole(user.getRole());


                List<Task> taskDetails =
                        taskRepository.findByEmailAndEmployee(
                                user.getEmail(),
                                user.getName()
                        );

                if(!taskDetails.isEmpty()){
                    Task task = taskDetails.get(taskDetails.size()-1);
                    response.setTask(task.getTask());
                    response.setRole(task.getRole());
                    response.setLocalDate(task.getDate());


                }





                List<Qr> qr =
                        qrRepository.findByEmail(user.getEmail());



                if (!qr.isEmpty()) {

                    response.setStatus("PRESENT");
                    response.setLocalDate(
                            qr.get(qr.size()-1).getLocalDate()
                    );

                } else {


                        response.setStatus("ABSENT");



                }

                result.add(response);
            }
        }

        return result;
    }

    @PostMapping("/Task")
    public ResponseEntity<?> assignTask(
            @RequestBody Task task) {

        List<Auth> user =
                authRepository.findByEmailAndName(
                        task.getEmail(),
                        task.getEmployee()
                );

        if (user.isEmpty()) {
            return ResponseEntity
                    .badRequest()
                    .body("Employee not found");
        }


        Auth employee = user.get(user.size() - 1);

        task.setEmployeeid(employee.getEmployeeid());
        task.setEmployee(employee.getName());
        task.setEmail(employee.getEmail());



        taskRepository.save(task);





        return ResponseEntity.ok(task);
    }

    @GetMapping("/AllTasks")
    public List<Task> getTasks() {
        return taskRepository.findAll();
    }

    @GetMapping("/ByDate")
    public AttendenceResponse getDet(
            @RequestParam LocalDate date) {

        return employeeService.getByDate(date);
    }

    @PostMapping("/UpdateStatus")

    public Task getstatus(@RequestBody Task task){
        String email = task.getEmail();
        String name = task.getEmployee();
        List<Task> tasks = taskRepository.findByEmailAndEmployee(email, name);


        if (!tasks.isEmpty()) {
            Task getTask = tasks.get(tasks.size() - 1);

            getTask.setRemarks(task.getRemarks());
            getTask.setCompletedStatus(task.getCompletedStatus());

            taskRepository.save(getTask);


        }

        return task;
    }

    @DeleteMapping("/TaskDelete")

    public String getDel(@RequestBody String employeeid){
        int Deltask = taskRepository.deleteByEmployeeid(employeeid);

        return Deltask + "Records Deleted";

    }

    @PutMapping("/TaskUpdate/{employeeid}")

    public Task Update(@PathVariable String employeeid , @RequestBody Task task){
        Optional<Task> Update = taskRepository.findByEmployeeid(employeeid);
        Task CurrentData = Update.get();

        CurrentData.setEmployee(task.getEmployee());
        CurrentData.setEmail(task.getEmail());
        CurrentData.setRole(task.getRole());
        CurrentData.setTask(task.getTask());


        return taskRepository.save(CurrentData);

    }

    @GetMapping("/myattendence/{startDate}/{endDate}/{email}")
    public AttendenceResponse getAttendence( @PathVariable LocalDate startDate , @PathVariable LocalDate endDate ,
                                             @PathVariable String email){
            LocalDate start = startDate;
            LocalDate end = endDate;


        AttendenceResponse response = new AttendenceResponse();

        List<Task> allTasks = new ArrayList<>();
        List<Qr> allQr = new ArrayList<>();

            for(LocalDate date=start; !date.isAfter(end);date=date.plusDays(1)){

                allTasks.addAll(taskRepository.findByDateAndEmail(date , email));
                allQr.addAll(qrRepository.findByLocalDateAndEmail(date , email));

            }
        response.setTaskData(allTasks);
        response.setQrData(allQr);
        return response;



        }






    }



