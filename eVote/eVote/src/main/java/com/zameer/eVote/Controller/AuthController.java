package com.zameer.eVote.Controller;

import com.zameer.eVote.Model.Role;
import com.zameer.eVote.Model.User;
import com.zameer.eVote.Service.JWTService;
import com.zameer.eVote.Service.UserSerivce;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public final class AuthController {

    private final UserSerivce userSerivce;
    private final JWTService jwtService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        System.out.println("User details: " + user);

        // Default role = VOTER
        if (user.getRole() == null) {
            user.setRole(Role.VOTER);
        }

        if (user.getUsername() == null || user.getPassword() == null) {
            return ResponseEntity.badRequest().body("Username and password required");
        }

        try {
            User newUser = userSerivce.register(user);
            return ResponseEntity.ok(newUser);
        } catch (Exception e) {
            e.printStackTrace(); // log full stack trace
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Error: " + e.getMessage());
        }
    }

    public record LoginReq(String username, String password) {}


    public record TokenRes(String token, String role) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginReq req) {
        try {
            User u = userSerivce.loadByUsername(req.username());

            if (!userSerivce.matches(req.password(), u.getPassword())) {
                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body("Invalid credentials");
            }

            String token = jwtService.generateTOken(
                    u.getUsername(),
                    List.of(u.getRole().name())
            );

            return ResponseEntity.ok(new TokenRes(token, u.getRole().name()));

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid credentials");
        }
    }
}
