package com.smartfarmer.repository;

import com.google.cloud.firestore.*;
import com.smartfarmer.model.Geofence;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Repository
public class GeofenceRepository {
    private static final String COLLECTION = "geofences";
    private final Firestore firestore;

    public GeofenceRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    public Optional<Geofence> findByAnimalId(String animalId) {
        try {
            DocumentSnapshot doc = firestore.collection(COLLECTION).document(animalId).get().get();
            if (!doc.exists()) return Optional.empty();
            Geofence g = doc.toObject(Geofence.class);
            if (g != null) g.setId(doc.getId());
            return Optional.ofNullable(g);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public Geofence upsert(Geofence geofence) {
        if (geofence.getAnimalId() == null || geofence.getAnimalId().isBlank()) {
            throw new IllegalArgumentException("animalId is required");
        }
        try {
            firestore.collection(COLLECTION).document(geofence.getAnimalId())
                    .set(geofence, SetOptions.merge())
                    .get();
            geofence.setId(geofence.getAnimalId());
            return geofence;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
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

