package com.example.movie.controller;

import com.example.movie.model.Actor;
import com.example.movie.model.Movie;
import com.example.movie.repository.ActorRepository;
import com.example.movie.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/movies")
@CrossOrigin
public class MovieController {
    @Autowired
    private MovieRepository movieRepository;
    @Autowired
    private ActorRepository actorRepository;

    @PostMapping("/uploads")
    public ResponseEntity<?> updateMovie(
            @RequestParam("title") String title,
            @RequestParam("code") String code,
            @RequestParam(value = "videoUrl", required = false) String videoUrl,
            @RequestParam(value = "actorNames", required = false, defaultValue = "") List<String> actorNames,
            @RequestParam(value = "image", required = false) MultipartFile file) throws IOException {

        String upperCode = code.toUpperCase().trim();

        if (movieRepository.existsByCodeIgnoreCase(upperCode)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Mã định danh (Code) '" + upperCode + "' đã tồn tại!"));
        }

        List<Actor> actors = actorNames.stream()
                .filter(name -> name != null && !name.isBlank())
                .map(name -> actorRepository.findByNameIgnoreCase(name.trim())
                        .orElseGet(() -> {
                            Actor newActor = new Actor();
                            newActor.setName(name.trim());
                            return actorRepository.save(newActor);
                        })
                ).collect(Collectors.toCollection(ArrayList::new));

        Movie movie = new Movie();
        movie.setTitle(title.trim());
        movie.setCode(upperCode);
        movie.setVideoUrl(videoUrl != null ? videoUrl.trim() : null);
        movie.setActors(actors);

        if (file != null && !file.isEmpty()) {
            Path uploadPath = Paths.get("uploads");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filepath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), filepath);
            movie.setImageUrl("/uploads/" + filename);
        }

        Movie savedMovie = movieRepository.save(movie);
        actorRepository.deleteOrphanActors();

        return ResponseEntity.ok(savedMovie);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editMovie(
            @PathVariable Long id,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "code", required = false) String code,
            @RequestParam(value = "videoUrl", required = false) String videoUrl,
            @RequestParam(value = "actorNames", required = false) List<String> actorNames,
            @RequestParam(value = "image", required = false) MultipartFile file,
            @RequestParam(value = "isImageDeleted", required = false, defaultValue = "false") boolean isImageDeleted) throws IOException {

        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phim với ID: " + id));

        if (title != null && !title.trim().isEmpty()) {
            movie.setTitle(title.trim());
        }

        if (videoUrl != null) {
            movie.setVideoUrl(videoUrl.trim());
        }

        if (code != null && !code.trim().isEmpty()) {
            String upperCode = code.toUpperCase().trim();
            if (!movie.getCode().equals(upperCode) && movieRepository.existsByCodeIgnoreCase(upperCode)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("message", "Mã code '" + upperCode + "' đã tồn tại ở phim khác!"));
            }
            movie.setCode(upperCode);
        }

        if (actorNames != null && !actorNames.isEmpty()) {
            List<Actor> actors = actorNames.stream()
                    .filter(name -> name != null && !name.trim().isEmpty())
                    .map(name -> actorRepository.findByNameIgnoreCase(name.trim())
                            .orElseGet(() -> {
                                Actor newActor = new Actor();
                                newActor.setName(name.trim());
                                return actorRepository.save(newActor);
                            })
                    )
                    .collect(Collectors.toCollection(ArrayList::new));
            movie.setActors(actors);
        }

        // --- XỬ LÝ ẢNH CHUYÊN SÂU ---

        // Trường hợp 1: Có upload file mới (Sẽ ghi đè file cũ)
        if (file != null && !file.isEmpty()) {
            // Xóa file cũ nếu có
            if (movie.getImageUrl() != null) {
                deletePhysicalFile(movie.getImageUrl());
            }

            Path uploadPath = Paths.get("uploads");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filepath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), filepath);
            movie.setImageUrl("/uploads/" + filename);
        }
        // Trường hợp 2: Không có file mới nhưng user ấn "x" xóa ảnh hiện tại
        else if (isImageDeleted) {
            if (movie.getImageUrl() != null) {
                deletePhysicalFile(movie.getImageUrl());
                movie.setImageUrl(null); // Xóa đường dẫn trong DB
            }
        }

        Movie savedMovie = movieRepository.save(movie);
        actorRepository.deleteOrphanActors(); // Dọn dẹp diễn viên không có phim
        return ResponseEntity.ok(savedMovie);
    }

    // Hàm hỗ trợ xóa file vật lý
    private void deletePhysicalFile(String imageUrl) {
        try {
            // Loại bỏ dấu "/" ở đầu để trỏ đúng đường dẫn tương đối (uploads/...)
            Path path = Paths.get(imageUrl.substring(1));
            Files.deleteIfExists(path);
        } catch (Exception e) {
            System.out.println("Cảnh báo: Không thể xóa file: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Movie> getMovieById(@PathVariable Long id) {
        return movieRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/delete")
    public String deleteMovie(@RequestParam("id") Long id){
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phim để xóa"));
        String title = movie.getTitle();
        if (movie.getImageUrl() != null) {
            deletePhysicalFile(movie.getImageUrl());
        }
        movieRepository.deleteById(id);
        actorRepository.deleteOrphanActors();
        return "Đã xóa phim: " + title;
    }

    @GetMapping("/search")
    public List<Movie> searchMovies(@RequestParam("keyword") String keyword) {
        return movieRepository.findByActorsNameContainingIgnoreCaseOrCodeContainingIgnoreCase(keyword, keyword);
    }

    @GetMapping("/actors")
    public List<Actor> getAllActors() {
        return actorRepository.findAll().stream()
                .filter(actor -> !actor.getMovies().isEmpty())
                .collect(Collectors.toList());
    }

    @GetMapping
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }
}