package com.term.driveshare.session;


import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter
public class CurrentUserModel {
    private static CurrentUserModel user;
    private Long userId;
    private String Username;
    

    private CurrentUserModel(){}

    public static CurrentUserModel getInstance(){
        if (user == null){;
            user = new CurrentUserModel();
            return user;
        }
        return user;
    }
}
