package com.example.kinopolka.service;

import com.example.kinopolka.jms.EntityEventPublisher;
import com.example.kinopolka.model.Director;
import com.example.kinopolka.repository.DirectorRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DirectorService {
    private final DirectorRepository directorRepository;
    private final EntityEventPublisher publisher;

    public DirectorService(DirectorRepository directorRepository, EntityEventPublisher publisher) {
        this.directorRepository = directorRepository;
        this.publisher = publisher;
    }

    public List<Director> findAll() {
        return directorRepository.findAll();
    }

    public Director findById(Long id) {
        return directorRepository.findById(id).orElseThrow();
    }

    public Director save(Director director) {
        boolean isCreate = (director.getId() == null);

        Director saved = directorRepository.save(director);

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("fullName", saved.getFullName());
        details.put("country", saved.getCountry());
        details.put("birthYear", saved.getBirthYear());

        publisher.publish(isCreate ? "CREATE" : "UPDATE", "Director", saved.getId(), details);

        return saved;
    }

    public void deleteById(Long id) {
        Director d = findById(id); // чтобы сохранить details до удаления

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("fullName", d.getFullName());
        details.put("country", d.getCountry());
        details.put("birthYear", d.getBirthYear());

        directorRepository.deleteById(id);

        publisher.publish("DELETE", "Director", id, details);
    }
}
