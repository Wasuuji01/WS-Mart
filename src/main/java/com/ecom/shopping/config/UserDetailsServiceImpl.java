package com.ecom.shopping.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.ecom.shopping.Models.UserDtls;
import com.ecom.shopping.Repository.UserRepo;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserRepo userRepo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
       UserDtls user = userRepo.findByEmail(username);
       if (user == null) {
            throw new UsernameNotFoundException("User not found");
       } else {
           return new CustomUser(user);
       }
    }
    
}
