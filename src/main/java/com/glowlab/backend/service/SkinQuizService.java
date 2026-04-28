package com.glowlab.backend.service;

import com.glowlab.backend.dto.request.QuizSubmitRequest;
import com.glowlab.backend.dto.response.QuizQuestionResponse;
import com.glowlab.backend.dto.response.SkinProfileResponse;
import com.glowlab.backend.entity.*;
import com.glowlab.backend.repository.*;
import jakarta.transaction.Transactional; // Import thư viện Transaction
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SkinQuizService {

    private final SkinQuizRepository skinQuizRepository;
    private final QuizAnswerRepository quizAnswerRepository;
    private final UserQuizResultRepository userQuizResultRepository;
    private final SkinProfileRepository skinProfileRepository;
    private final UserRepository userRepository;

    // 👇 THÊM @Transactional VÀO ĐÂY ĐỂ FIX LỖI LAZY LOADING
    @Transactional
    public List<QuizQuestionResponse> getActiveQuiz() {
        SkinQuiz quiz = skinQuizRepository.findByIsActiveTrue()
                .orElseThrow(() -> new RuntimeException("No active quiz found"));

        // Lúc này Session vẫn mở, Hibernate có thể lấy questions thoải mái
        return quiz.getQuestions().stream().map(q -> {
            QuizQuestionResponse dto = new QuizQuestionResponse();
            dto.setId(q.getId());
            dto.setContent(q.getContent());
            dto.setQuestionType(q.getQuestionType());
            
            List<QuizQuestionResponse.QuizAnswerDTO> answerDTOs = q.getAnswers().stream().map(a -> {
                QuizQuestionResponse.QuizAnswerDTO aDto = new QuizQuestionResponse.QuizAnswerDTO();
                aDto.setId(a.getId());
                aDto.setContent(a.getContent());
                return aDto;
            }).collect(Collectors.toList());
            
            dto.setAnswers(answerDTOs);
            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional
    public SkinProfileResponse submitQuiz(QuizSubmitRequest request) {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        userQuizResultRepository.deleteByUserId(user.getId());

        // Map điểm cho Skin Type
        Map<String, Integer> skinTypeScores = new HashMap<>();
        skinTypeScores.put("Oily", 0);
        skinTypeScores.put("Dry", 0);
        skinTypeScores.put("Combination", 0);
        skinTypeScores.put("Normal", 0);

        // Map điểm cho Sensitivity
        Map<String, Integer> sensitivityScores = new HashMap<>();
        sensitivityScores.put("High", 0);
        sensitivityScores.put("Low", 0);

        // Map điểm cho Concerns
        Map<String, Integer> concernScores = new HashMap<>();
        concernScores.put("Acne", 0);
        concernScores.put("Aging", 0);
        concernScores.put("Dullness", 0);
        concernScores.put("Pores", 0);
        concernScores.put("DarkSpots", 0);

        List<QuizAnswer> selectedAnswers = quizAnswerRepository.findAllById(request.getAnswerIds());

        for (QuizAnswer ans : selectedAnswers) {
            UserQuizResult result = UserQuizResult.builder()
                    .user(user)
                    .question(ans.getQuestion())
                    .answer(ans)
                    .build();
            userQuizResultRepository.save(result);

            String tag = ans.getScoreTag();
            if (tag != null) {
                if (skinTypeScores.containsKey(tag)) {
                    skinTypeScores.put(tag, skinTypeScores.get(tag) + 1);
                } else if (sensitivityScores.containsKey(tag)) {
                    sensitivityScores.put(tag, sensitivityScores.get(tag) + 1);
                } else if (concernScores.containsKey(tag)) {
                    concernScores.put(tag, concernScores.get(tag) + 1);
                }
            }
        }

        // Xác định Skin Type (Lấy thằng cao điểm nhất)
        String finalSkinType = "Normal";
        if (!selectedAnswers.isEmpty()) {
            finalSkinType = Collections.max(skinTypeScores.entrySet(), Map.Entry.comparingByValue()).getKey();
        }

        // Xác định Sensitivity
        String finalSensitivity = sensitivityScores.get("High") > sensitivityScores.get("Low") ? "High" : "Low";

        // Xác định Concern chính (Lấy thằng cao nhất, nếu 0 hết thì "None")
        String finalConcern = "None";
        Map.Entry<String, Integer> maxConcern = Collections.max(concernScores.entrySet(), Map.Entry.comparingByValue());
        if (maxConcern.getValue() > 0) {
            finalConcern = maxConcern.getKey();
        }

        SkinProfile profile = skinProfileRepository.findByUserId(user.getId())
                .orElse(SkinProfile.builder().user(user).build());

        profile.setSkinType(finalSkinType);
        profile.setSensitivity(finalSensitivity);
        profile.setConcern(finalConcern);
        
        skinProfileRepository.save(profile);

        return SkinProfileResponse.builder()
                .id(profile.getId())
                .skinType(profile.getSkinType())
                .sensitivity(profile.getSensitivity())
                .concern(profile.getConcern())
                .build();
    }
    
    // Xem Profile cũng cần Transactional nếu bạn muốn load thêm quan hệ lazy sau này
    @Transactional
    public SkinProfileResponse getMyProfile() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();

        SkinProfile profile = skinProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Skin profile not found. Please take the quiz first."));

        return SkinProfileResponse.builder()
                .id(profile.getId())
                .skinType(profile.getSkinType())
                .sensitivity(profile.getSensitivity())
                .concern(profile.getConcern())
                .build();
    }
}