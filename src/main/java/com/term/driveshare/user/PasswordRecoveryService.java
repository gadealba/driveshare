package com.term.driveshare.user;

import org.springframework.stereotype.Service;

import com.term.driveshare.session.CurrentUserModel;

@Service 
public class PasswordRecoveryService {
    private QuestionHandler questionHandler;
    public UserService userService;
    private UserModel user;
    public PasswordRecoveryService(UserService userService){
        this.userService = userService;
    }
   
    public UserModel passwordRecoveryquestion(String answer,String newPassword){
        user = userService.getById(CurrentUserModel.getInstance().getUserId()); // logged in user is utilized. 
        PasswordRecord pr = new PasswordRecord(user.getAnswer1(),user.getAnswer2(),user.getAnswer3()); // sets up the correct answers.
        questionHandler = new FirstQuestionHandler(pr); // creates the process of finding correct answer.
        boolean hasPassed = questionHandler.isCorrect(answer);
        if(hasPassed){
            return userService.changePassword(user,newPassword);
        }
        // returns if true if typed in answer is == to a correct answer from user's saved answer.
        return null;
    }
}
