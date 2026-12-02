package com.example.backend.entitete;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface KategorijaBaza extends JpaRepository<Kategorija, Long> {
    List<Kategorija> findAllByOrderByNazivAsc();
    boolean existsByNazivIgnoreCase(String naziv);
    boolean existsByNazivIgnoreCaseAndIdNot(String naziv, Long id);
    boolean existsByNadrejena_Id(Long nadrejenaId);
}
