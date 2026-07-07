package com.question.questionService.service;


import com.question.questionService.dao.QuestionDao;
import com.question.questionService.model.Question;
import com.question.questionService.model.QuestionWrapper;
import com.question.questionService.model.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class QuestionService {

    @Autowired
    QuestionDao questiondao;

    public ResponseEntity<List<Question>> getallQuestions() {

       try {
           return new ResponseEntity<>(questiondao.findAll(), HttpStatus.OK);
       } catch (Exception e) {
           e.printStackTrace();
       }
        return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST);
       }

    public ResponseEntity<List<Question>> getAllQuestionsByCategory(String category) {
     try{
         return new ResponseEntity<>(questiondao.findByCategory(category), HttpStatus.OK);
     }catch(Exception e){
         e.printStackTrace();
     }
        return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST);
    }


    public ResponseEntity<String> addQuestion(Question question) {
        questiondao.save(question);
         try{
             return new ResponseEntity<>("success",HttpStatus.CREATED);
         } catch (Exception e) {
             e.printStackTrace();
         }
         return new ResponseEntity<>("fail",HttpStatus.BAD_REQUEST);
    }

    public ResponseEntity<List<Integer>> getQuestionsForQuiz(String category, Integer numQuestion) {

        List<Integer> question = questiondao.findRandomQuestionsByCategory(category,numQuestion);
        return new ResponseEntity<>(question,HttpStatus.OK);
    }


    public ResponseEntity<List<QuestionWrapper>> getQuestions(List<Integer> questionId) {
         List<QuestionWrapper> wrappers = new ArrayList<>();
        List<Question> questions = new ArrayList<>();

        for(Integer id : questionId){
            questions.add(questiondao.findById(Long.valueOf(id)).get());
        }

        for(Question question : questions){
            QuestionWrapper wrapper = new QuestionWrapper();
            wrapper.setId(question.getId());
            wrapper.setQuestionTitle(question.getQuestionTitle());
            wrapper.setOption1(question.getOption1());
            wrapper.setOption2(question.getOption2());
            wrapper.setOption3(question.getOption3());
            wrapper.setOption4(question.getOption4());
            wrappers.add(wrapper);


        }


        return new ResponseEntity<>(wrappers,HttpStatus.OK);
    }

    public ResponseEntity<Integer> getScore(List<Response> responeses){
        int right=0;

        for(Response response : responeses){
            Question question = questiondao.findById(Long.valueOf(response.getId())).get();
            if(response.getResponse().equals(question.getRightAnswer())){
                right++;
            }
        }
        return new ResponseEntity<>(right,HttpStatus.OK);
    }
}
