package com.ecom.shopping.ServiceImpliments;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ecom.shopping.Models.UserDtls;
import com.ecom.shopping.Repository.UserRepo;
import com.ecom.shopping.Service.UserService;
import com.ecom.shopping.util.AppConstant;

@Service
public class UserServiceImp implements UserService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDtls saveUser(UserDtls user) {
      user.setRole("ROLE_USER");
      user.setIsEnable(true);
      user.setAccountNonLocked(true);
      user.setFailedAttempt(0);

      String encodedPassword = passwordEncoder.encode(user.getPassword());
      user.setPassword(encodedPassword);
      UserDtls saveUser = userRepo.save(user);
      return saveUser;
    }

    @Override
    public UserDtls getUserByEmail(String email) {
       return userRepo.findByEmail(email);
    }

    @Override
    public List<UserDtls> getAllUsers(String role) {
        return userRepo.findByRole(role);
    }

    @Override
    public Boolean updateAccountStatus(int id, Boolean status) {
        Optional<UserDtls> user = userRepo.findById(id);
        if (user.isPresent()) {
            UserDtls userDtls = user.get();
            userDtls.setIsEnable(status);
            userRepo.save(userDtls);
            return true;
        }
        return false;
    }

    @Override
    public void increaseFailedAttempt(UserDtls user) {
       int attempt = user.getFailedAttempt() + 1;
       user.setFailedAttempt(attempt);
       userRepo.save(user);
    }

    @Override
    public void userAccountLock(UserDtls user) {
        user.setAccountNonLocked(false);
        user.setLockTime(new Date(System.currentTimeMillis()));
        userRepo.save(user);
    }

    @Override
    public boolean unlockAccountTimeExpired(UserDtls user) {
       long lockTime = user.getLockTime().getTime();
       long unLockTime = lockTime + AppConstant.UNLOCK_DURATUION_TIME;
       
       long currentTime = System.currentTimeMillis();
       if (unLockTime < currentTime) {
            user.setAccountNonLocked(true);
            user.setFailedAttempt(0);
            user.setLockTime(null);
            userRepo.save(user);
            return true;
       }
       return false;
    }

    @Override
    public void resetAttempt(int userid) {
        throw new UnsupportedOperationException("Unimplemented method 'resetAttempt'");
    }

    @Override
    public void updateResetToken(String email, String resetToken) {
       UserDtls findByEmail =  userRepo.findByEmail( email);
       findByEmail.setResetToken(resetToken);
       userRepo.save(findByEmail);
    }

    @Override
    public UserDtls getUserByToken(String token) {
        return userRepo.findByResetToken(token);
        
    }

    @Override
    public UserDtls updateUser(UserDtls user) {
        return userRepo.save(user);
    } 
    
}
