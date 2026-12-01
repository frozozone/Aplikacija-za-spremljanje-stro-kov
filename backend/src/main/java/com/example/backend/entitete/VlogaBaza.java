package com.example.backend.entitete;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface VlogaBaza extends JpaRepository<Vloga, Long> {
    Optional<Vloga> findByNaziv(String naziv);
}
