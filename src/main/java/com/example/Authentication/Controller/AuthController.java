package com.example.Authentication.Controller;

import com.example.Authentication.Repository.AuthRepository;
import com.example.Authentication.Service.AuthService;
import com.example.Authentication.JwtUtils;
import com.example.Authentication.models.Auth;
import com.example.Authentication.models.GenerateEmpid;
import com.example.Authentication.models.Qr;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController

@RequestMapping("/Auth")
public class AuthController {
    @Autowired

    private AuthService authService;
    @Autowired
    private GenerateEmpid generateEmpid;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AuthRepository authRepository;
    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/Register")

    public ResponseEntity<?> createUser(@RequestBody Auth auth){
        if(authService.UserCheck(auth)){
              return new ResponseEntity<>("User Already Exist" , HttpStatus.CONFLICT);
        }
        auth.setRole("USER");
        String rawpassword = auth.getPassword();
        String hashedPassword = passwordEncoder.encode(rawpassword);
        auth.setPassword(hashedPassword);
        String name = auth.getName();
        auth.setName(name);


        auth.setEmployeeid(generateEmpid.getid());


        authService.createAuth(auth);

        String email = auth.getEmail();
        String token = jwtUtils.generateToken(email);




        return ResponseEntity.ok(
                Map.of(
                        "token" ,token ,
                        "role", auth.getRole()
                )
        );

    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody Auth auth){
        String email = auth.getEmail();
        String password = auth.getPassword();
        var loginUser = authRepository.findByEmail(email);

        if (loginUser.isEmpty()) {
            return new ResponseEntity<>("User not found", HttpStatus.NOT_FOUND);
        }

        Auth Optional = loginUser.get();

        if(!passwordEncoder.matches(password,Optional.getPassword())){
            return new ResponseEntity<>("Invalid User" , HttpStatus.CONFLICT);

        }


        String token = jwtUtils.generateToken(email);
        return ResponseEntity.ok(
                Map.of(
                        "token" , token ,
                        "role" , Optional.getRole(),
                        "profileCompleted", Optional.isProfileCompleted()
                )
        );
    }

   // @GetMapping()

    @GetMapping("/users")

    public String getTest(){
        return "User is Authenticated";

    }
    @GetMapping("/profile")
    public Optional<Auth> getProfile(){
        Auth auth = new Auth();
        Authentication authen =
                SecurityContextHolder.getContext().getAuthentication();
        String email = authen.getName();

        auth.setEmail(email);

        return authService.createProfile(auth);



    }


    @PutMapping("/completeProfile")
    public ResponseEntity<String> completeProfile(@RequestBody Auth request , Authentication authentication){

        String email = authentication.getName();


        Optional<Auth> user = authRepository.findByEmail(email);


        Auth contents = user.get();

        if (contents.getName() == null || contents.getName().isEmpty()){

            contents.setName(request.getName());
            contents.setPassword(passwordEncoder.encode(request.getPassword()));
            contents.setRole("USER");
            contents.setEmployeeid(generateEmpid.getid());
            contents.setProfileCompleted(true);




            authRepository.save(contents);

            return ResponseEntity.ok("Profile Completed");
        }

        return new ResponseEntity<>("User Already exist" , HttpStatus.CONFLICT);

    }


}
