package com.smartfarmer.repository;

import com.google.cloud.firestore.*;
import com.smartfarmer.model.HealthRecord;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Repository
public class HealthHistoryRepository {
    private static final String COLLECTION = "health_history";
    private final Firestore firestore;

    public HealthHistoryRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    public HealthRecord create(HealthRecord record) {
        try {
            DocumentReference ref = firestore.collection(COLLECTION).document();
            record.setId(ref.getId());
            ref.set(record).get();
            return record;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public List<HealthRecord> listRecentForAnimal(String animalId, int limit) {
        try {
            Query q = firestore.collection(COLLECTION)
                    .whereEqualTo("animalId", animalId)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .limit(limit);
            List<QueryDocumentSnapshot> docs = q.get().get().getDocuments();
            List<HealthRecord> result = new ArrayList<>();
            for (QueryDocumentSnapshot doc : docs) {
                HealthRecord r = doc.toObject(HealthRecord.class);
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

