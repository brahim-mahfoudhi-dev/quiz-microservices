package com.jv.quiz_service.service;


import com.jv.quiz_service.dto.QuizDTO;
import com.jv.quiz_service.feign.QuizInterface;
import com.jv.quiz_service.model.QuestionWrapper;
import com.jv.quiz_service.model.Quiz;
import com.jv.quiz_service.model.Response;
import com.jv.quiz_service.repository.QuizRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizRepository quizRepository;

    private final QuizInterface quizInterface;

    public ResponseEntity<String> createQuiz(String category, int numQ, String title) {
      List<Long> questions = Objects.requireNonNull(quizInterface.getQuestionsForQuiz(category, numQ).getBody())
              .stream()
              .map(Long::valueOf)
              .collect(Collectors.toList());
      Quiz quiz = Quiz.builder()
              .title(title)
              .questionIds(questions)
              .build();

        quizRepository.save(quiz);
      return ResponseEntity.ok("Success");
    }

    public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(Long id) {
       Optional<Quiz> quiz = quizRepository.findById(id);
       List<Long> quizIds = quiz.get().getQuestionIds();
       return quizInterface.getQuestionsFromId(quizIds);
    }

    public ResponseEntity<Integer> calculateResult(long id, List<Response> responses) {
        return quizInterface.getScore(responses);
    }
}
