package com.obi.watoto.ControllerClass;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/video")
public class FlashVideoController {

//    private final String PEXELS_KEY = "Api";
private final String PEXELS_KEY = "UNd8P2jHZDckiFIHRvNgLJlaph07mkMPa961HyBYpdJOERuGZDObDvFm";

    @GetMapping
    public String showFlashCards(Model model) {

        String word = "they are fishing";

        String url = "https://api.pexels.com/videos/search?query="
                + word + "&per_page=15";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", PEXELS_KEY);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response =
                restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        List<String> videoUrls = new ArrayList<>();

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.getBody());
            JsonNode videos = root.path("videos");

            for (JsonNode video : videos) {
                JsonNode files = video.path("video_files");
                if (files.isArray() && files.size() > 0) {
                    String videoUrl = files.get(0).path("link").asText();
                    videoUrls.add(videoUrl);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        model.addAttribute("word", word);
        model.addAttribute("videos", videoUrls);

        return "MyBelovedTwins/VideoCards/video";
    }
}

