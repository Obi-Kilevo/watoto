package com.obi.watoto.ControllerClass;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.obi.watoto.EntityClass.VerbEntity;
import com.obi.watoto.RepositoryClass.VerbRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.web.client.RestTemplate;
import org.springframework.core.io.ClassPathResource; // ADD THIS IMPORT

@Controller
@RequestMapping("/verb")
public class VerbController {


    @Autowired
    private VerbRepository verbRepository;

    private int currentLevel = 1;
    private String currentWord = "";
    private Set<String> allWords = new HashSet<>();
    private String validationResult = "";
    private List<String> apiImages = new ArrayList<>();


//    private Set<String> kid1Words = new HashSet<>();
//    private Set<String> kid2Words = new HashSet<>();
    private final String kid1Name = "张洛郡";
    private final String kid2Name = "张洺瑄";
//    private final String PEXELS_KEY = "API";

    private final String PEXELS_KEY = "Jr5hIxMYBgxwWwUHi3108eA72VCWTgVLVvHYSndJtUsHs0gFk9zKCvZs";

    @EventListener
    public void loadWordList(ContextRefreshedEvent event) throws IOException {
        try {
            // FIXED: Using ClassPathResource correctly
            ClassPathResource resource = new ClassPathResource("20k.txt");
            allWords = Files.lines(Paths.get(resource.getFile().toURI()))
                    .map(String::toUpperCase)
                    .collect(Collectors.toSet());
            System.out.println("Loaded " + allWords.size() + " words from bundle");
        } catch (Exception e) {
            allWords = new HashSet<>();
            System.out.println("Word list not found, continuing without validation");
            e.printStackTrace();
        }
    }

//    @GetMapping("/board")
//    public String showBoard(Model model) {
//        int targetLength = getTargetLength(currentLevel);
//
//        model.addAttribute("currentWord", currentWord);
//        model.addAttribute("currentLevel", currentLevel);
//        model.addAttribute("targetLength", targetLength);
//        model.addAttribute("validationResult", validationResult);
//        model.addAttribute("apiImages", apiImages);
//        model.addAttribute("kid1Name", kid1Name);
//        model.addAttribute("kid2Name", kid2Name);
//        model.addAttribute("kid1Words", kid1Words);
//        model.addAttribute("kid2Words", kid2Words);
//
//        return "MyBelovedTwins/verb/board.html";
//    }


    @GetMapping("/board")
    public String showBoard(Model model) {
        int targetLength = getTargetLength(currentLevel);

        // Get word counts from database instead of Sets
        long kid1WordCount = verbRepository.countByKidName(kid1Name);
        long kid2WordCount = verbRepository.countByKidName(kid2Name);

        model.addAttribute("currentWord", currentWord);
        model.addAttribute("currentLevel", currentLevel);
        model.addAttribute("targetLength", targetLength);
        model.addAttribute("validationResult", validationResult);
        model.addAttribute("apiImages", apiImages);
        model.addAttribute("kid1Name", kid1Name);
        model.addAttribute("kid2Name", kid2Name);
        model.addAttribute("kid1WordCount", kid1WordCount);
        model.addAttribute("kid2WordCount", kid2WordCount);

        return "MyBelovedTwins/verb/board.html";
    }


    @PostMapping("/addLetter")
    public String addLetter(@RequestParam String letter) {
        int targetLength = getTargetLength(currentLevel);

        if(currentWord.length() < targetLength) {
            currentWord += letter.toUpperCase();

            if(currentWord.length() == targetLength) {
                if(allWords.contains(currentWord)) {
                    validationResult = "✅";
                    fetchImagesFromAPI(currentWord); // Fetch API images only for correct words
                } else {
                    validationResult = "❌";
                    apiImages.clear(); // No images for incorrect words
                }
            } else {
                validationResult = "";
                apiImages.clear();
            }
        }
        return "redirect:/verb/board";
    }

    private void fetchImagesFromAPI(String word) {
        apiImages.clear();
        String url = "https://api.pexels.com/v1/search?query=" + word + "&per_page=15";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", PEXELS_KEY);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        RestTemplate restTemplate = new RestTemplate();

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.getBody());
            JsonNode photos = root.path("photos");

            for (JsonNode photo : photos) {
                String imageUrl = photo.path("src").path("medium").asText();
                apiImages.add(imageUrl);
            }
            System.out.println("Fetched " + apiImages.size() + " images for word: " + word);
        } catch (Exception e) {
            e.printStackTrace();
            apiImages.clear();
        }
    }


//    @PostMapping("/assignToKid1")
//    public String assignToKid1() {
//        if (validationResult.equals("✅")) {
//            kid1Words.add(currentWord);
//            currentWord = "";
//            validationResult = "";
//            apiImages.clear();
//        }
//        return "redirect:/verb/board";
//    }
//
//    @PostMapping("/assignToKid2")
//    public String assignToKid2() {
//        if (validationResult.equals("✅")) {
//            kid2Words.add(currentWord);
//            currentWord = "";
//            validationResult = "";
//            apiImages.clear();
//        }
//        return "redirect:/verb/board";
//    }


    @PostMapping("/assignToKid1")
    public String assignToKid1() {
        if (validationResult.equals("✅")) {
            // Check if word already exists for this kid
            if (!verbRepository.existsByWordAndKidName(currentWord, kid1Name)) {
                // Create new entity and save to database
                VerbEntity verbEntity = new VerbEntity();
                verbEntity.setWord(currentWord);
                verbEntity.setKidName(kid1Name);
                verbEntity.setImageUrls(new ArrayList<>(apiImages));
                verbRepository.save(verbEntity);
            }

            currentWord = "";
            validationResult = "";
            apiImages.clear();
        }
        return "redirect:/verb/board";
    }

    @PostMapping("/assignToKid2")
    public String assignToKid2() {
        if (validationResult.equals("✅")) {
            // Check if word already exists for this kid
            if (!verbRepository.existsByWordAndKidName(currentWord, kid2Name)) {
                // Create new entity and save to database
                VerbEntity verbEntity = new VerbEntity();
                verbEntity.setWord(currentWord);
                verbEntity.setKidName(kid2Name);
                verbEntity.setImageUrls(new ArrayList<>(apiImages));
                verbRepository.save(verbEntity);
            }

            currentWord = "";
            validationResult = "";
            apiImages.clear();
        }
        return "redirect:/verb/board";
    }




    @PostMapping("/rub")
    public String rubLetter() {
        if (!currentWord.isEmpty()) {
            currentWord = currentWord.substring(0, currentWord.length() - 1);
            validationResult = "";
            apiImages.clear();
        }
        return "redirect:/verb/board";
    }

    @PostMapping("/reset")
    public String resetWord() {
        currentWord = "";
        validationResult = "";
        apiImages.clear();
        return "redirect:/verb/board";
    }

    @PostMapping("/nextLevel")
    public String nextLevel() {
        currentLevel++;
        currentWord = "";
        validationResult = "";
        apiImages.clear();
        return "redirect:/verb/board";
    }

    @PostMapping("/previousLevel")
    public String previousLevel() {
        if (currentLevel > 1) {
            currentLevel--;
            currentWord = "";
            validationResult = "";
            apiImages.clear();
        }
        return "redirect:/verb/board";
    }

//    @PostMapping("/cleanScores")
//    public String cleanScores() {
//        kid1Words.clear();
//        kid2Words.clear();
//        return "redirect:/verb/board";
//    }

    @PostMapping("/cleanScores")
    public String cleanScores() {
        verbRepository.deleteAll();
        return "redirect:/verb/board";
    }

//    @GetMapping("/kid1History")
//    public String showKid1History(Model model) {
//        model.addAttribute("kidName", kid1Name);
//        model.addAttribute("kidWords", kid1Words);
//        return "MyBelovedTwins/verb/kidHistory";
//    }
//
//    @GetMapping("/kid2History")
//    public String showKid2History(Model model) {
//        model.addAttribute("kidName", kid2Name);
//        model.addAttribute("kidWords", kid2Words);
//        return "MyBelovedTwins/verb/kidHistory";
//    }


    @PostMapping("/deleteImage")
    @ResponseBody
    public String deleteImage(@RequestParam Long wordId, @RequestParam String imageUrl) {
        try {
            Optional<VerbEntity> wordOpt = verbRepository.findById(wordId);
            if (wordOpt.isPresent()) {
                VerbEntity word = wordOpt.get();
                word.getImageUrls().remove(imageUrl);
                verbRepository.save(word);
                return "success";
            }
            return "error";
        } catch (Exception e) {
            return "error";
        }
    }



    @GetMapping("/kid1History")
    public String showKid1History(Model model) {
        List<VerbEntity> kidWords = verbRepository.findByKidName(kid1Name);
        model.addAttribute("kidName", kid1Name);
        model.addAttribute("kidWords", kidWords);
        return "MyBelovedTwins/verb/kidHistory";
    }

    @GetMapping("/kid2History")
    public String showKid2History(Model model) {
        List<VerbEntity> kidWords = verbRepository.findByKidName(kid2Name);
        model.addAttribute("kidName", kid2Name);
        model.addAttribute("kidWords", kidWords);
        return "MyBelovedTwins/verb/kidHistory";
    }


    private int getTargetLength(int level) {
        return level + 1;
    }
}





//private final String PEXELS_KEY = "Jr5hIxMYBgxwWwUHi3108eA72VCWTgVLVvHYSndJtUsHs0gFk9zKCvZs";