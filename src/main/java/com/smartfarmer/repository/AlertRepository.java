package com.smartfarmer.repository;

import com.google.cloud.firestore.*;
import com.smartfarmer.model.Alert;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@Repository
public class AlertRepository {
    private static final String COLLECTION = "alerts";
    private final Firestore firestore;

    public AlertRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    public Alert create(Alert alert) {
        try {
            DocumentReference ref = firestore.collection(COLLECTION).document();
            alert.setId(ref.getId());
            ref.set(alert).get();
            return alert;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Alert> findById(String id) {
        try {
            DocumentSnapshot doc = firestore.collection(COLLECTION).document(id).get().get();
            if (!doc.exists()) return Optional.empty();
            Alert alert = doc.toObject(Alert.class);
            if (alert != null) alert.setId(doc.getId());
            return Optional.ofNullable(alert);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Alert> findByFarmerId(String farmerId, int limit) {
        try {
            Query q = firestore.collection(COLLECTION)
                    .whereEqualTo("farmerId", farmerId)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .limit(limit);
            List<QueryDocumentSnapshot> docs = q.get().get().getDocuments();
            List<Alert> result = new ArrayList<>();
            for (QueryDocumentSnapshot doc : docs) {
                Alert a = doc.toObject(Alert.class);
                if (a != null) a.setId(doc.getId());
                result.add(a);
            }
            return result;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public long countUnread(String farmerId) {
        try {
            Query q = firestore.collection(COLLECTION)
                    .whereEqualTo("farmerId", farmerId)
                    .whereEqualTo("isRead", false);
            return q.get().get().size();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public void markRead(String alertId) {
        try {
            firestore.collection(COLLECTION).document(alertId)
                    .update("isRead", true)
                    .get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public void markPdfSent(String alertId, java.time.Instant sentAt) {
        try {
            firestore.collection(COLLECTION).document(alertId)
                    .update(Map.of("pdfSent", true, "pdfSentAt", sentAt))
                    .get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }
}

