package com.term.driveshare.user;

import org.springframework.stereotype.Service;

import com.term.driveshare.session.CurrentUserModel;
import com.term.driveshare.session.SessionService;


@Service 
public class PasswordRecoveryService {
    private QuestionHandler questionHandler;
    public UserService userService;
    private UserModel user;
    private SessionService sessionService;
    public PasswordRecoveryService(UserService userService,SessionService sessionService){
        this.userService = userService;
        this.sessionService = sessionService;
    }
   
    public UserModel passwordRecoveryquestion(String answer,String newPassword){
        if(sessionService.getCurrentUserModel() == null){
            return null;
        }
        user = userService.getById(CurrentUserModel.getInstance().getUserId()); // logged in user is utilized. 
        PasswordRecord pr = new PasswordRecord(user.getAnswer1(),user.getAnswer2(),user.getAnswer3()); // sets up the correct answers.
        questionHandler = new FirstQuestionHandler(pr); // creates the process of finding correct answer.
        boolean hasPassed = questionHandler.isCorrect(answer);
        if(hasPassed){
             // returns true if the user's answer is equal to one of the correct answers from the user's saved answers.
            return userService.changePassword(user,newPassword);
        }
       
        return null;
    }
}
