package com.Quiz.QuizMicro.feign;


import com.Quiz.QuizMicro.model.QuestionWrapper;
import com.Quiz.QuizMicro.model.Response;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "QUESTIONSERVICE")
public interface QuizFeign {

    @GetMapping("question/generate")
    public ResponseEntity<List<Integer>> generateQues
            (@RequestParam String category, @RequestParam Integer numQuestion);

    @PostMapping("question/getQuestions")
    public ResponseEntity<List<QuestionWrapper>> getQuestions(@RequestBody List<Integer> questionId);

    @PostMapping("question/getScore")
    public ResponseEntity<Integer> getScore(@RequestBody List<Response> responese) ;
}
