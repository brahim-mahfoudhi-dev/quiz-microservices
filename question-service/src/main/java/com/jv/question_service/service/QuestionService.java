package com.jv.question_service.service;

import com.jv.question_service.model.Question;
import com.jv.question_service.model.QuestionWrapper;
import com.jv.question_service.model.Response;
import com.jv.question_service.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;

    // Generic helper method
    private <T> ResponseEntity<T> safeExecute(Supplier<T> supplier) {
        try {
            T result = supplier.get();
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    public ResponseEntity<List<Question>> getAllQuestions() {
        return safeExecute(questionRepository::findAll);
    }

    public ResponseEntity<List<Question>> getQuestionsByCategory(String category) {
        return safeExecute(() -> questionRepository.findByCategory(category));
    }

    public ResponseEntity<Question> addQuestion(Question question) {
        return safeExecute(() -> questionRepository.save(question));
    }

    public ResponseEntity<List<Integer>> getQuestionsForQuiz(String categoryName, int numQuestions) {
        List<Integer> questions = questionRepository.findRandomQuestionsByCategory(categoryName, numQuestions);
        return ResponseEntity.ok(questions);
    }

    public ResponseEntity<List<QuestionWrapper>> getQuestionsFromId(List<Long> questionsIds) {
        List<Question> questions = new ArrayList<>();

        for (Long questionsId : questionsIds) {
            questions.add(questionRepository.findById(questionsId).get());
        }

        List<QuestionWrapper> questionWrappers = questions.stream().map(question -> new QuestionWrapper(question.getId(), question.getQuestionTitle(), question.getOption1(), question.getOption2(), question.getOption3(), question.getOption4())).toList();
        return ResponseEntity.ok(questionWrappers);
    }

    public ResponseEntity<Integer> getScore(List<Response> responses) {
        int result = 0;
        for (int i = 0; i < responses.size(); i++) {
            Question question = questionRepository.findById(responses.get(0).getId()).get();
            if (responses.get(i).getResponse().equals(question.getRightAnswer())) {
                result += 1;
            }
        }
        return ResponseEntity.ok(result);
    }
}
