package com.smartfarmer.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.smartfarmer.model.Farmer;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Repository
public class FarmerRepository {
    private static final String COLLECTION = "farmers";

    private final Firestore firestore;

    public FarmerRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    public Optional<Farmer> findById(String id) {
        try {
            DocumentSnapshot doc = firestore.collection(COLLECTION).document(id).get().get();
            if (!doc.exists()) return Optional.empty();
            Farmer farmer = doc.toObject(Farmer.class);
            if (farmer != null) farmer.setId(doc.getId());
            return Optional.ofNullable(farmer);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Farmer> findByUsername(String username) {
        if (username == null || username.isBlank()) return Optional.empty();
        try {
            ApiFuture<QuerySnapshot> q = firestore.collection(COLLECTION)
                    .whereEqualTo("username", username.trim())
                    .limit(1)
                    .get();
            List<QueryDocumentSnapshot> docs = q.get().getDocuments();
            if (docs.isEmpty()) return Optional.empty();
            QueryDocumentSnapshot doc = docs.get(0);
            Farmer farmer = doc.toObject(Farmer.class);
            if (farmer != null) farmer.setId(doc.getId());
            return Optional.ofNullable(farmer);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public Farmer create(Farmer farmer) {
        try {
            DocumentReference ref = firestore.collection(COLLECTION).document();
            farmer.setId(ref.getId());
            ref.set(farmer).get();
            return farmer;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public void update(String id, Farmer partial) {
        try {
            firestore.collection(COLLECTION).document(id).set(partial, SetOptions.merge()).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public List<QueryDocumentSnapshot> listAllDocs() {
        try {
            return firestore.collection(COLLECTION).get().get().getDocuments();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }
}

