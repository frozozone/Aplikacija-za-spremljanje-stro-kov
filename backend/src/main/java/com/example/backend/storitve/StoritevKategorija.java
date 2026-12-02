package com.example.backend.storitve;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.entitete.Kategorija;
import com.example.backend.entitete.KategorijaBaza;
import com.example.backend.entitete.StrosekBaza;

@Service
public class StoritevKategorija {
    private static final String NAPAKA_IMENA = "Ime kategorije mora vsebovati med 2 in 60 znakov.";

    private final KategorijaBaza kategorijaBaza;
    private final StrosekBaza strosekBaza;

    public StoritevKategorija(KategorijaBaza kategorijaBaza, StrosekBaza strosekBaza) {
        this.kategorijaBaza = kategorijaBaza;
        this.strosekBaza = strosekBaza;
    }

    @Transactional(readOnly = true)
    public List<Kategorija> prikaziVse() {
        return kategorijaBaza.findAllByOrderByNazivAsc();
    }

    @Transactional
    public Kategorija dodaj(KategorijaZahteva zahteva) {
        String ime = preveriIme(zahteva.ime());
        preveriUnikatnost(ime, null);

        Kategorija kategorija = new Kategorija();
        kategorija.setNaziv(ime);
        kategorija.setNadrejena(poisciNadrejeno(zahteva.nadrejenaId()));
        return kategorijaBaza.save(kategorija);
    }

    @Transactional
    public Kategorija preimenuj(Long id, KategorijaZahteva zahteva) {
        Kategorija kategorija = poisci(id);
        String ime = preveriIme(zahteva.ime());
        preveriUnikatnost(ime, id);
        kategorija.setNaziv(ime);
        return kategorijaBaza.save(kategorija);
    }

    @Transactional
    public void izbrisi(Long id) {
        Kategorija kategorija = poisci(id);
        List<Kategorija> podkategorije = kategorijaBaza.findAllByOrderByNazivAsc().stream()
            .filter(element -> element.getNadrejena() != null && element.getNadrejena().getId().equals(id))
            .toList();

        if (strosekBaza.existsByKategorija_Id(id)
            || podkategorije.stream().anyMatch(podkategorija -> strosekBaza.existsByKategorija_Id(podkategorija.getId()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Kategorije ni mogoče izbrisati, ker se uporablja pri zabeleženih stroških.");
        }
        if (!podkategorije.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Kategorije ni mogoče izbrisati, ker vsebuje podkategorije. Najprej izbrišite podkategorije.");
        }
        kategorijaBaza.delete(kategorija);
    }

    private String preveriIme(String ime) {
        String normaliziranoIme = ime == null ? "" : ime.trim();
        if (normaliziranoIme.length() < 2 || normaliziranoIme.length() > 60) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, NAPAKA_IMENA);
        }
        return normaliziranoIme;
    }

    private void preveriUnikatnost(String ime, Long id) {
        boolean obstaja = id == null
            ? kategorijaBaza.existsByNazivIgnoreCase(ime)
            : kategorijaBaza.existsByNazivIgnoreCaseAndIdNot(ime, id);
        if (obstaja) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Kategorija s tem imenom že obstaja.");
        }
    }

    private Kategorija poisciNadrejeno(Long nadrejenaId) {
        if (nadrejenaId == null) {
            return null;
        }
        Kategorija nadrejena = poisci(nadrejenaId);
        if (nadrejena.getNadrejena() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Podkategorija ne more biti nadrejena kategorija.");
        }
        return nadrejena;
    }

    private Kategorija poisci(Long id) {
        return kategorijaBaza.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Kategorija ne obstaja."));
    }
}
