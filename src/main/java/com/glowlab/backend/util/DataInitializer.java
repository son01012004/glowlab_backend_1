package com.glowlab.backend.util;

import com.glowlab.backend.entity.Category;
import com.glowlab.backend.entity.Product;
import com.glowlab.backend.entity.QuizAnswer;
import com.glowlab.backend.entity.QuizQuestion;
import com.glowlab.backend.entity.SkinQuiz;
import com.glowlab.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SkinQuizRepository skinQuizRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final QuizAnswerRepository quizAnswerRepository;

    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private UserQuizResultRepository userQuizResultRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // 1. Re-seed Quiz if needed
        if (quizQuestionRepository.count() < 5) {
            // Xóa theo thứ tự để tránh lỗi khóa ngoại (Foreign Key Constraint)
            userQuizResultRepository.deleteAll(); // Xóa kết quả làm bài trước
            quizAnswerRepository.deleteAll();     // Sau đó xóa câu trả lời
            quizQuestionRepository.deleteAll();   // Sau đó xóa câu hỏi
            skinQuizRepository.deleteAll();       // Cuối cùng xóa quiz
            seedQuiz();
        }

        // 2. Enrich Products if they have no categories or skin types
        enrichProducts();
    }

    private void enrichProducts() {
        List<Product> products = productRepository.findAll();
        if (products.isEmpty()) return;

        // Ensure we have some categories
        String[] catNames = {"Skincare", "Cleansers", "Moisturizers", "Treatments", "Sunscreen", "Masks", "Fragrance"};
        List<Category> categories = new ArrayList<>();
        for (String name : catNames) {
            Category cat = categoryRepository.findByName(name).orElseGet(() -> {
                Category newCat = new Category();
                newCat.setName(name);
                return categoryRepository.save(newCat);
            });
            categories.add(cat);
        }

        String[] skinTypes = {"Oily", "Dry", "Combination", "Normal", "Sensitive"};
        Random random = new Random();

        List<Product> toUpdate = new ArrayList<>();
        for (Product p : products) {
            boolean pUpdated = false;
            String name = p.getName().toLowerCase();

            // Match Category based on keywords
            if (p.getCategory() == null) {
                Category matchedCat = null;
                if (name.contains("cleanse") || name.contains("wash")) matchedCat = findCat(categories, "Cleansers");
                else if (name.contains("moistur") || name.contains("cream") || name.contains("gel")) matchedCat = findCat(categories, "Moisturizers");
                else if (name.contains("serum") || name.contains("ampoule") || name.contains("oil")) matchedCat = findCat(categories, "Treatments");
                else if (name.contains("sun") || name.contains("spf") || name.contains("uv")) matchedCat = findCat(categories, "Sunscreen");
                else if (name.contains("mask") || name.contains("sheet")) matchedCat = findCat(categories, "Masks");
                else if (name.contains("parfum") || name.contains("fragrance") || name.contains("spray")) matchedCat = findCat(categories, "Fragrance");
                
                if (matchedCat == null) matchedCat = categories.get(random.nextInt(categories.size()));
                p.setCategory(matchedCat);
                pUpdated = true;
            }

            // Match Image based on category or keyword
            if (p.getImageUrl() == null || p.getImageUrl().isEmpty() || p.getImageUrl().contains("placeholder") || p.getImageUrl().contains("picsum")) {
                String catName = p.getCategory().getName();
                String imgUrl = "https://images.unsplash.com/photo-1556228720-195a672e8a03?auto=format&fit=crop&w=400&h=400"; // Default cleanser
                
                if (catName.equals("Moisturizers")) imgUrl = "https://images.unsplash.com/photo-1601049541289-9b1b7abc7020?auto=format&fit=crop&w=400&h=400";
                else if (catName.equals("Treatments")) imgUrl = "https://images.unsplash.com/photo-1620916566398-39f1143ab7be?auto=format&fit=crop&w=400&h=400";
                else if (catName.equals("Sunscreen")) imgUrl = "https://images.unsplash.com/photo-1526067766-029474296094?auto=format&fit=crop&w=400&h=400";
                else if (catName.equals("Masks")) imgUrl = "https://images.unsplash.com/photo-1596755389378-c31d21fd1273?auto=format&fit=crop&w=400&h=400";
                else if (catName.equals("Fragrance")) imgUrl = "https://images.unsplash.com/photo-1541643600914-78b084683601?auto=format&fit=crop&w=400&h=400";
                else if (catName.equals("Skincare")) imgUrl = "https://images.unsplash.com/photo-1611080626919-7cf5a9dbab5b?auto=format&fit=crop&w=400&h=400";

                p.setImageUrl(imgUrl);
                pUpdated = true;
            }

            if (p.getSkinType() == null || p.getSkinType().isEmpty()) {
                p.setSkinType(skinTypes[random.nextInt(skinTypes.length)]);
                pUpdated = true;
            }

            if (pUpdated) {
                toUpdate.add(p);
            }
        }
        if (!toUpdate.isEmpty()) {
            productRepository.saveAll(toUpdate);
            System.out.println(">>> Enriched " + toUpdate.size() + " products with RELEVANT data.");
        }
    }

    private Category findCat(List<Category> list, String name) {
        return list.stream().filter(c -> c.getName().equals(name)).findFirst().orElse(null);
    }

    private void seedQuiz() {
        SkinQuiz quiz = SkinQuiz.builder()
                .title("PHÂN TÍCH DA CHUYÊN SÂU")
                .isActive(true)
                .build();
        skinQuizRepository.save(quiz);

        // --- CÂU HỎI 1: SKIN TYPE ---
        QuizQuestion q1 = QuizQuestion.builder()
                .content("Sau khi rửa mặt 1 tiếng, da của bạn cảm thấy như thế nào?")
                .questionType("SINGLE")
                .quiz(quiz)
                .build();
        quizQuestionRepository.save(q1);
        
        saveAnswers(q1, Arrays.asList(
                createAnswer(q1, "Căng bóng, nhiều dầu khắp mặt", "Oily"),
                createAnswer(q1, "Khô căng, bong tróc nhẹ", "Dry"),
                createAnswer(q1, "Dầu vùng chữ T, khô vùng má", "Combination"),
                createAnswer(q1, "Bình thường, không quá dầu hay khô", "Normal")
        ));

        // --- CÂU HỎI 2: PORES ---
        QuizQuestion q2 = QuizQuestion.builder()
                .content("Tình trạng lỗ chân lông trên mặt bạn?")
                .questionType("SINGLE")
                .quiz(quiz)
                .build();
        quizQuestionRepository.save(q2);

        saveAnswers(q2, Arrays.asList(
                createAnswer(q2, "Lỗ chân lông to, dễ thấy", "Oily"),
                createAnswer(q2, "Lỗ chân lông nhỏ, hầu như không thấy", "Dry"),
                createAnswer(q2, "To ở vùng mũi và trán", "Combination"),
                createAnswer(q2, "Bình thường", "Normal")
        ));

        // --- CÂU HỎI 3: SENSITIVITY ---
        QuizQuestion q3 = QuizQuestion.builder()
                .content("Da bạn có thường xuyên bị đỏ hoặc châm chích khi dùng mỹ phẩm mới?")
                .questionType("SINGLE")
                .quiz(quiz)
                .build();
        quizQuestionRepository.save(q3);

        saveAnswers(q3, Arrays.asList(
                createAnswer(q3, "Thường xuyên, da rất nhạy cảm", "High"),
                createAnswer(q3, "Đôi khi, tùy loại sản phẩm", "High"),
                createAnswer(q3, "Hiếm khi hoặc không bao giờ", "Low")
        ));

        // --- CÂU HỎI 4: CONCERNS ---
        QuizQuestion q4 = QuizQuestion.builder()
                .content("Vấn đề da nào làm bạn lo lắng nhất hiện nay?")
                .questionType("SINGLE")
                .quiz(quiz)
                .build();
        quizQuestionRepository.save(q4);

        saveAnswers(q4, Arrays.asList(
                createAnswer(q4, "Mụn trứng cá, mụn đầu đen", "Acne"),
                createAnswer(q4, "Nếp nhăn, da chảy xệ", "Aging"),
                createAnswer(q4, "Da xỉn màu, không đều màu", "Dullness"),
                createAnswer(q4, "Lỗ chân lông to", "Pores"),
                createAnswer(q4, "Nám, tàn nhang", "DarkSpots")
        ));

        // --- CÂU HỎI 5: LIFESTYLE ---
        QuizQuestion q5 = QuizQuestion.builder()
                .content("Bạn có thường xuyên tiếp xúc với ánh nắng mặt trời không?")
                .questionType("SINGLE")
                .quiz(quiz)
                .build();
        quizQuestionRepository.save(q5);

        saveAnswers(q5, Arrays.asList(
                createAnswer(q5, "Rất nhiều, làm việc ngoài trời", "Aging"),
                createAnswer(q5, "Vừa phải, có dùng kem chống nắng", "Normal"),
                createAnswer(q5, "Ít khi ra ngoài", "Dullness")
        ));
    }

    private QuizAnswer createAnswer(QuizQuestion q, String content, String tag) {
        return QuizAnswer.builder()
                .question(q)
                .content(content)
                .scoreTag(tag)
                .build();
    }

    private void saveAnswers(QuizQuestion q, List<QuizAnswer> answers) {
        quizAnswerRepository.saveAll(answers);
    }
}
