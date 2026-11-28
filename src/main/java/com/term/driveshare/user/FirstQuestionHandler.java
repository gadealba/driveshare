package com.term.driveshare.user;

public class FirstQuestionHandler extends QuestionHandler {
    private String correctAnswer;
    private SecondQuestionHandler question2;
    public FirstQuestionHandler(PasswordRecord pr){
        super(pr); 
        question2 = new SecondQuestionHandler(pr);
        correctAnswer = pr.a1();
    }
    public boolean isCorrect(String answer){
        if (answer.equals(correctAnswer)){
            return true;
        }
        else{return question2.isCorrect(answer);}
    }
}
