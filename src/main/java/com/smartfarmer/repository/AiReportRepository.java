package com.smartfarmer.repository;

import com.google.cloud.firestore.*;
import com.smartfarmer.model.AiReport;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Repository
public class AiReportRepository {
    private static final String COLLECTION = "ai_reports";
    private final Firestore firestore;

    public AiReportRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    public AiReport create(AiReport report) {
        try {
            DocumentReference ref = firestore.collection(COLLECTION).document();
            report.setId(ref.getId());
            ref.set(report).get();
            return report;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<AiReport> findLatestForAnimal(String farmerId, String animalId) {
        try {
            Query q = firestore.collection(COLLECTION)
                    .whereEqualTo("farmerId", farmerId)
                    .whereEqualTo("animalId", animalId)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .limit(1);
            List<QueryDocumentSnapshot> docs = q.get().get().getDocuments();
            if (docs.isEmpty()) return Optional.empty();
            QueryDocumentSnapshot doc = docs.get(0);
            AiReport r = doc.toObject(AiReport.class);
            if (r != null) r.setId(doc.getId());
            return Optional.ofNullable(r);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public List<AiReport> listForAnimal(String farmerId, String animalId, int limit) {
        try {
            Query q = firestore.collection(COLLECTION)
                    .whereEqualTo("farmerId", farmerId)
                    .whereEqualTo("animalId", animalId)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .limit(limit);
            List<QueryDocumentSnapshot> docs = q.get().get().getDocuments();
            List<AiReport> result = new ArrayList<>();
            for (QueryDocumentSnapshot doc : docs) {
                AiReport r = doc.toObject(AiReport.class);
                if (r != null) r.setId(doc.getId());
                result.add(r);
            }
            return result;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }
}

