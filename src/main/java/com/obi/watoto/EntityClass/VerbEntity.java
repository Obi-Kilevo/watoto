package com.obi.watoto.EntityClass;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "watoto")
public class VerbEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "word", nullable = false)
    private String word;

    @Column(name = "kid_name", nullable = false)
    private String kidName;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now(); // ADD THIS DEFAULT

    @ElementCollection
    @CollectionTable(
            name = "watoto_images",
            joinColumns = @JoinColumn(name = "watoto_id")
    )
    @Column(name = "image_url")
    private List<String> imageUrls = new ArrayList<>();
    public VerbEntity() {
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }

    public String getKidName() {
        return kidName;
    }

    public void setKidName(String kidName) {
        this.kidName = kidName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }

    @Override
    public String toString() {
        return "VerbEntity{" +
                "id=" + id +
                ", word='" + word + '\'' +
                ", kidName='" + kidName + '\'' +
                ", createdAt=" + createdAt +
                ", imageUrls=" + imageUrls +
                '}';
    }
}