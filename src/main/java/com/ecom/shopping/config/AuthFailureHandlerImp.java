package com.ecom.shopping.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import com.ecom.shopping.Models.UserDtls;
import com.ecom.shopping.Repository.UserRepo;
import com.ecom.shopping.Service.UserService;
import com.ecom.shopping.util.AppConstant;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthFailureHandlerImp extends SimpleUrlAuthenticationFailureHandler {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private UserService userService;

    @SuppressWarnings("null")
    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, 
    AuthenticationException exception) throws IOException, ServletException {

        String email = request.getParameter("username");
        UserDtls userDtls = userRepo.findByEmail(email);

        if (userDtls == null) {

        if (userDtls.getIsEnable()) {
            if (userDtls.getAccountNonLocked()) {
                
                if (userDtls.getFailedAttempt() < AppConstant.MAX_FAILED_ATTEMP) {
                    userService.increaseFailedAttempt(userDtls);
                    exception = new LockedException("You wrong attempt " + userDtls.getFailedAttempt() + " times" );
                }else {
                    userService.userAccountLock(userDtls);
                    exception = new LockedException("Your account is locked for " + AppConstant.UNLOCK_DURATUION_TIME/1000 + " Minutes");
                }
            }else {
                if (userService.unlockAccountTimeExpired(userDtls)) {
                    exception = new LockedException("Your account is unlocked!! Please try again");
                }else {
                    exception = new LockedException("Your account is locked for " + AppConstant.UNLOCK_DURATUION_TIME/1000 + "Minutes");         
                } 
            }
        }else {
            exception = new LockedException("Your account is inactive");
        }
    }else {
        exception = new LockedException("Email or password is incorrect");
    }
            
        super.setDefaultFailureUrl("/signin?error");
        super.onAuthenticationFailure(request, response, exception);
    }
}
   
