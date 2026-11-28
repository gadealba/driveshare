package com.term.driveshare.session;

import org.springframework.stereotype.Service;

import com.term.driveshare.user.UserService;

@Service 
public class SessionService {
    private UserService userService;
    private CurrentUserModel user;
    public SessionService(UserService userService){
        this.userService = userService;
    }

    public CurrentUserRecord login (SessionRecord sr){
        if(user != null){
            return new CurrentUserRecord(-1L,"");
        }
        Long userId = userService.login(sr);
        if(userId != -1){ // user is found thus CurrentUser is now populated and cannot be reassigned until termination.
            user = CurrentUserModel.getInstance();
            user.setUserId(userId);

            // gets the username of the instance of the database where userid is found
            user.setUsername(userService.getById(userId).getUsername()); 
            return new CurrentUserRecord(user.getUserId(),user.getUsername());
        }
        return null;
    }
    public void logout(){
        user = null; // null should allow users to login again.
    }
    public CurrentUserRecord getCurrentUser(){
        if (user == null){
            return null; // there is no user to get back.
        }
        return new CurrentUserRecord(user.getUserId(), user.getUsername());
    }
    public CurrentUserModel getCurrentUserModel(){
        return user;
    }
}
