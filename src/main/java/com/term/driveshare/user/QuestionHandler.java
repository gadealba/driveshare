package com.term.driveshare.user;

public abstract class QuestionHandler {
    private PasswordRecord pr;
    public QuestionHandler(PasswordRecord pr){this.pr = pr;}
    public abstract boolean isCorrect(String answer);
}
