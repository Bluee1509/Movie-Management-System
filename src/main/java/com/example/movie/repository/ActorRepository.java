package com.example.movie.repository;

import com.example.movie.model.Actor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface ActorRepository extends JpaRepository<Actor,Long> {
    @Transactional
    @Modifying
    @Query("DELETE FROM Actor a WHERE a.movies IS EMPTY")
    void deleteOrphanActors();
    Optional<Actor> findByNameIgnoreCase(String name);

}
