package com.example.kinopolka.service;

import com.example.kinopolka.dto.FilmForm;
import com.example.kinopolka.jms.EntityEventPublisher;
import com.example.kinopolka.model.Director;
import com.example.kinopolka.model.Film;
import com.example.kinopolka.repository.DirectorRepository;
import com.example.kinopolka.repository.FilmRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class FilmService {
    private final FilmRepository filmRepository;
    private final DirectorRepository directorRepository;
    private final EntityEventPublisher publisher;

    public FilmService(FilmRepository filmRepository,
                       DirectorRepository directorRepository,
                       EntityEventPublisher publisher) {
        this.filmRepository = filmRepository;
        this.directorRepository = directorRepository;
        this.publisher = publisher;
    }

    public List<Film> findAll() {
        return filmRepository.findAll();
    }

    public Film findById(Long id) {
        return filmRepository.findById(id).orElseThrow();
    }

    public void deleteById(Long id) {
        Film f = findById(id);

        Map<String, Object> details = filmDetails(f);

        filmRepository.deleteById(id);

        publisher.publish("DELETE", "Film", id, details);
    }

    public List<Film> findByDirector(Long directorId) {
        return filmRepository.findByDirectorIdOrderByRatingDesc(directorId);
    }

    public Film createFromForm(FilmForm form) {
        Director director = directorRepository.findById(form.getDirectorId()).orElseThrow();

        Film film = new Film();
        film.setTitle(form.getTitle());
        film.setReleaseYear(form.getReleaseYear());
        film.setDurationMin(form.getDurationMin());
        film.setRating(form.getRating());      // важно: тип должен совпадать с Film.rating
        film.setDescription(form.getDescription());
        film.setDirector(director);

        Film saved = filmRepository.save(film);

        publisher.publish("CREATE", "Film", saved.getId(), filmDetails(saved));
        return saved;
    }

    public Film updateFromForm(Long id, FilmForm form) {
        Film film = findById(id);
        Director director = directorRepository.findById(form.getDirectorId()).orElseThrow();

        film.setTitle(form.getTitle());
        film.setReleaseYear(form.getReleaseYear());
        film.setDurationMin(form.getDurationMin());
        film.setRating(form.getRating());      // важно: тип должен совпадать с Film.rating
        film.setDescription(form.getDescription());
        film.setDirector(director);

        Film saved = filmRepository.save(film);

        publisher.publish("UPDATE", "Film", saved.getId(), filmDetails(saved));
        return saved;
    }

    public FilmForm toForm(Film film) {
        FilmForm form = new FilmForm();
        form.setId(film.getId());
        form.setTitle(film.getTitle());
        form.setReleaseYear(film.getReleaseYear());
        form.setDurationMin(film.getDurationMin());
        form.setRating(film.getRating()); // важно: тип должен совпадать с FilmForm.rating
        form.setDescription(film.getDescription());
        form.setDirectorId(film.getDirector().getId());
        return form;
    }

    private Map<String, Object> filmDetails(Film f) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("title", f.getTitle());
        details.put("releaseYear", f.getReleaseYear());
        details.put("durationMin", f.getDurationMin());
        details.put("rating", f.getRating());
        details.put("description", f.getDescription());
        if (f.getDirector() != null) {
            details.put("directorId", f.getDirector().getId());
            details.put("directorName", f.getDirector().getFullName());
        }
        return details;
    }
}
