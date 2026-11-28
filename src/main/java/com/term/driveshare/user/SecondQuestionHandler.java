package com.term.driveshare.user;

public class SecondQuestionHandler extends QuestionHandler {
    private String correctAnswer;
    private ThirdQuestionHandler question3;
    public SecondQuestionHandler(PasswordRecord pr){
        super(pr);
        correctAnswer = pr.a2();
        question3 = new ThirdQuestionHandler(pr);
    }
    public boolean isCorrect(String answer){
        System.out.println("\n\nIM INSIDE OF Q2ISCORRECT\n"+answer.equals(correctAnswer)+"-----------");
        if(answer.equals(correctAnswer)){
            return true;
        }
        else{return question3.isCorrect(answer);}
        }
}
