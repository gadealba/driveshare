package com.term.driveshare.user;

public class ThirdQuestionHandler extends QuestionHandler{
    private String correctAnswer;
    public ThirdQuestionHandler(PasswordRecord pr){
        super(pr);
        correctAnswer = pr.a3();
    }
    public boolean isCorrect(String answer){
        System.out.println("\n\nIM INSIDE OF Q3ISCORRECT\n"+answer.equals(correctAnswer)+"-----------");
        return answer.equals(correctAnswer);
    }
}
