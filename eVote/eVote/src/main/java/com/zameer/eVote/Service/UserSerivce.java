package com.zameer.eVote.Service;

import com.zameer.eVote.Model.Role;
import com.zameer.eVote.Model.User;
import com.zameer.eVote.Repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserSerivce {

    @Autowired
    AuthenticationManager authenticationManager;
    @Autowired
    private UserRepo userRepo;
    @Autowired
    JWTService jwtService;

    public  List<User> GetAllUsers() {
        return userRepo.findAll();
    }

   private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public User register(User user) {
        System.out.println("From Service "+user);
       if (user.getRole() == null) user.setRole(Role.VOTER);
       user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEnabled(true);
        System.out.println("From Service "+user);
        return userRepo.save(user);
    }

//    public String verifyUser(User user) {
//        try {
//            Authentication authentication = authenticationManager
//                    .authenticate(new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword()));
//            if (authentication.isAuthenticated()) {
//                return jwtService.generateTOken(user.getUsername(), List.of(user.getRole().name()));
//            }
//        }catch (Exception e) {
//            return "fail to Verify User";
//        }
//        return "fail to Verify User";
//    }

    public User loadByUsername(String username) {
        return userRepo.findByUsername(username).orElseThrow();
    }

    public boolean matches(String raw, String encoded) {
        return passwordEncoder.matches(raw, encoded);
    }

    public List<User> all() { return userRepo.findAll(); }
}

