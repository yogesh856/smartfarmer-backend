package com.smartfarmer.repository;

import com.google.cloud.firestore.*;
import com.smartfarmer.model.Animal;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Repository
public class AnimalRepository {
    private static final String COLLECTION = "animals";
    private final Firestore firestore;

    public AnimalRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    public Optional<Animal> findById(String animalId) {
        try {
            DocumentSnapshot doc = firestore.collection(COLLECTION).document(animalId).get().get();
            if (!doc.exists()) return Optional.empty();
            Animal animal = doc.toObject(Animal.class);
            if (animal != null) animal.setId(doc.getId());
            return Optional.ofNullable(animal);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public Animal upsert(Animal animal) {
        if (animal.getId() == null || animal.getId().isBlank()) {
            throw new IllegalArgumentException("animalId is required");
        }
        try {
            firestore.collection(COLLECTION).document(animal.getId()).set(animal, SetOptions.merge()).get();
            return animal;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Animal> findByIds(List<String> ids) {
        List<Animal> result = new ArrayList<>();
        if (ids == null || ids.isEmpty()) return result;
        for (String id : ids) {
            findById(id).ifPresent(result::add);
        }
        return result;
    }

    public void delete(String animalId) {
        try {
            firestore.collection(COLLECTION).document(animalId).delete().get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }
}

