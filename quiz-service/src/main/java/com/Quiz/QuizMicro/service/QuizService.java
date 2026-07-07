package com.Quiz.QuizMicro.service;


import com.Quiz.QuizMicro.dao.QuizDao;
import com.Quiz.QuizMicro.feign.QuizFeign;
import com.Quiz.QuizMicro.model.QuestionWrapper;
import com.Quiz.QuizMicro.model.Quiz;
import com.Quiz.QuizMicro.model.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class QuizService {
    @Autowired
    QuizDao quizdao;

    @Autowired
    QuizFeign quizfeign;

    public ResponseEntity<String> createQuiz(String category, Integer numQ, String title) {


        List<Integer> question = quizfeign.generateQues(category,numQ).getBody();

         Quiz quiz = new Quiz();

         quiz.setTitle(title);
         quiz.setQuestionsId(question);
         quizdao.save(quiz);

         return new ResponseEntity<>("success", HttpStatus.OK);

    }

    public ResponseEntity<List<QuestionWrapper>> getQuestions(Integer id) {
            Quiz quiz= quizdao.findById(id).get();
            List<Integer> questionid = quiz.getQuestionsId();
            ResponseEntity<List<QuestionWrapper>> questions = quizfeign.getQuestions(questionid);

         return questions;
    }

    public ResponseEntity<Integer> calResponse(Long id, List<Response> responses) {
//
        ResponseEntity<Integer> right= quizfeign.getScore(responses);
        return right;
    }
}
