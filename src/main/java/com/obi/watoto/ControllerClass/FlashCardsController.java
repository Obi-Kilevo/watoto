package com.obi.watoto.ControllerClass;
import org.springframework.web.bind.annotation.RequestMapping;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.obi.watoto.EntityClass.FlashCardsEntity;
import com.obi.watoto.RepositoryClass.FlashCardsRepository;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;


    @Controller
    @RequestMapping("/flash") // Add this if missing (ensures correct URL mapping)
    public class FlashCardsController {


        private final String PEXELS_KEY = "Jr5hIxMYBgxwWwUHi3108eA72VCWTgVLVvHYSndJtUsHs0gFk9zKCvZs";


        //        private final String PEXELS_KEY = "YOUR_ACTUAL_PEXELS_API_KEY";
        private final FlashCardsRepository flashCardsRepository;

        public FlashCardsController(FlashCardsRepository flashCardsRepository) {
            this.flashCardsRepository = flashCardsRepository;
        }

        // Show levels selection page
        @GetMapping
        public String showLevels(Model model) {
            List<Integer> levels = flashCardsRepository.findDistinctLevels();
            model.addAttribute("levels", levels);
            return "MyBelovedTwins/FlashCards/levels";
        }

        // Show flashcards for a specific level
        @GetMapping("/level/{level}")
        public String showFlashCardsByLevel(@PathVariable Integer level, Model model) {
            List<FlashCardsEntity> flashcards = flashCardsRepository.findByLevel(level);

            if (flashcards.isEmpty()) {
                flashcards = createSampleFlashcardsForLevel(level);
            }

            model.addAttribute("level", level);
            model.addAttribute("flashcards", flashcards);
            return "MyBelovedTwins/FlashCards/flashcards";
        }

        // Add new flashcard form
        @GetMapping("/add")
        public String showAddFlashcardForm(Model model) {
            model.addAttribute("flashcard", new FlashCardsEntity());
            return "MyBelovedTwins/FlashCards/add-flashcard";
        }

        // Delete flashcard
        @PostMapping("/delete/{id}")
        public String deleteFlashcard(@PathVariable Long id) {
            Optional<FlashCardsEntity> flashcard = flashCardsRepository.findById(id);
            if (flashcard.isPresent()) {
                Integer level = flashcard.get().getLevel();
                flashCardsRepository.deleteById(id);
                return "redirect:/flash/level/" + level;
            }
            return "redirect:/flash";
        }

        // Edit flashcard form
        @GetMapping("/edit/{id}")
        public String showEditFlashcardForm(@PathVariable Long id, Model model) {
            Optional<FlashCardsEntity> flashcard = flashCardsRepository.findById(id);
            if (flashcard.isPresent()) {
                model.addAttribute("flashcard", flashcard.get());
                return "MyBelovedTwins/FlashCards/edit-flashcard";
            }
            return "redirect:/flash";
        }


        @PostMapping("/update/{id}")
        public String updateFlashcard(@PathVariable Long id, @ModelAttribute FlashCardsEntity updatedFlashcard) {
            // Debug 1: Log received ID and data
            System.out.println("UPDATE REQUEST - ID: " + id + ", Word: " + updatedFlashcard.getWord());

            Optional<FlashCardsEntity> existingFlashcard = flashCardsRepository.findById(id);
            if (existingFlashcard.isPresent()) {
                // Debug 2: Confirm flashcard found
                System.out.println("Flashcard found: " + existingFlashcard.get().getId());

                FlashCardsEntity flashcard = existingFlashcard.get();
                flashcard.setWord(updatedFlashcard.getWord());
                flashcard.setEnglishName(updatedFlashcard.getEnglishName());
                flashcard.setChineseName(updatedFlashcard.getChineseName());
                flashcard.setLevel(updatedFlashcard.getLevel());

//                 TEMP: Disable Pexels (test if image fetch is breaking it)
                 String newImageUrl = fetchImageForWord(updatedFlashcard.getWord());
                 flashcard.setImageUrl(newImageUrl);

                flashCardsRepository.save(flashcard);
                System.out.println("Flashcard updated successfully"); // Debug 3: Confirm save
                return "redirect:/flash/level/" + flashcard.getLevel();
            } else {
                System.out.println("ERROR: Flashcard with ID " + id + " NOT FOUND"); // Critical error log
                return "redirect:/flash";
            }
        }
        // Save new flashcard
        @PostMapping("/save")
        public String saveFlashcard(@ModelAttribute FlashCardsEntity flashcard) {
            String imageUrl = fetchImageForWord(flashcard.getWord());
            flashcard.setImageUrl(imageUrl);
            flashCardsRepository.save(flashcard);
            return "redirect:/flash/level/" + flashcard.getLevel();
        }

        // API endpoint to get image for a word
        @GetMapping("/image/{word}")
        @ResponseBody
        public String getImageForWord(@PathVariable String word) {
            return fetchImageForWord(word);
        }

        // FIXED: Returns up to 3 comma-separated image URLs
        private String fetchImageForWord(String word) {
            String url = "https://api.pexels.com/v1/search?query=" + word + "&per_page=4";

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", PEXELS_KEY);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            RestTemplate restTemplate = new RestTemplate();
            try {
                ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(response.getBody());
                JsonNode photos = root.path("photos");

                if (photos.isArray() && photos.size() > 0) {
                    List<String> imageUrls = new ArrayList<>();
                    for (int i = 0; i < Math.min(3, photos.size()); i++) {
                        String imageUrl = photos.get(i).path("src").path("medium").asText();
                        if (!imageUrl.isEmpty()) {
                            imageUrls.add(imageUrl);
                        }
                    }
                    // Ensure we always return exactly 3 URLs
                    while (imageUrls.size() < 3) {
                        imageUrls.add("https://picsum.photos/300/300?random=" + word + imageUrls.size());
                    }
                    return String.join(",", imageUrls);

//


                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return "";
        }

        private List<FlashCardsEntity> createSampleFlashcardsForLevel(Integer level) {
            List<FlashCardsEntity> sampleCards = new ArrayList<>();

            Map<Integer, List<List<String>>> levelData = new HashMap<>();
            levelData.put(1, Arrays.asList(
                    Arrays.asList("apple", "Apple", "苹果"),
                    Arrays.asList("cat", "Cat", "猫"),
                    Arrays.asList("house", "House", "房子")
            ));
            levelData.put(2, Arrays.asList(
                    Arrays.asList("bicycle", "Bicycle", "自行车"),
                    Arrays.asList("garden", "Garden", "花园"),
                    Arrays.asList("kitchen", "Kitchen", "厨房")
            ));
            levelData.put(3, Arrays.asList(
                    Arrays.asList("universe", "Universe", "宇宙"),
                    Arrays.asList("technology", "Technology", "技术"),
                    Arrays.asList("environment", "Environment", "环境")
            ));

            List<List<String>> words = levelData.getOrDefault(level,
                    Arrays.asList(Arrays.asList("sample", "Sample", "样品"))
            );

            for (List<String> wordData : words) {
                FlashCardsEntity card = new FlashCardsEntity(
                        wordData.get(0), wordData.get(1), wordData.get(2), level
                );
                card.setImageUrl(fetchImageForWord(wordData.get(0)));
                sampleCards.add(card);
            }
            flashCardsRepository.saveAll(sampleCards);
            return sampleCards;
        }



        @RequestMapping("/cardOne")
        public String showCards() {
            return "MyBelovedTwins/FlashCards/CardOne";
        }
    }







//        private final String PEXELS_KEY = "Jr5hIxMYBgxwWwUHi3108eA72VCWTgVLVvHYSndJtUsHs0gFk9zKCvZs";


