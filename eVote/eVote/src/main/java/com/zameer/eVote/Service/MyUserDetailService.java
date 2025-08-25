package com.zameer.eVote.Service;

import com.zameer.eVote.Model.User;
import com.zameer.eVote.Repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MyUserDetailService implements UserDetailsService {

   @Autowired
   private UserRepo  userRepo;

   private MyUserPrinciple myUserPrinciple;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user=userRepo.findUsersByUsername(username);
        if(user==null){
            throw new UsernameNotFoundException(username);
        }
        return new MyUserPrinciple(user);
    }
}
