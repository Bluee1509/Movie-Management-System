package com.example.movie.model;

import jakarta.persistence.*;
import java.util.List;
//Test push thành công - 13/05/2026
//test tiep
@Entity
@Table(name ="movies")
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(unique = true, nullable = false)
    private String code;

    private String imageUrl;

    @Column(name = "video_url", length = 2000)
    private String videoUrl; // Đã thêm thành công

    @ManyToMany
    @JoinTable(name ="movie_actor",
            joinColumns = @JoinColumn(name ="movie_id"),
            inverseJoinColumns = @JoinColumn(name ="actor_id"))
    private List<Actor> actors;

    public Movie() {
    }

    // Cập nhật Constructor để nhận thêm videoUrl
    public Movie(Long id, String title, String code, String imageUrl, String videoUrl, List<Actor> actors) {
        this.id = id;
        this.title = title;
        this.code = code;
        this.imageUrl = imageUrl;
        this.videoUrl = videoUrl;
        this.actors = actors;
    }

    // --- Bổ sung Getter và Setter cho videoUrl (QUAN TRỌNG) ---
    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    // --- Các Getter/Setter cũ ---
    public List<Actor> getActors() { return actors; }
    public void setActors(List<Actor> actors) { this.actors = actors; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}