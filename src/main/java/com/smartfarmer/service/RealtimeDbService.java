package com.smartfarmer.service;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.smartfarmer.dto.LiveAnimalDataResponse;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class RealtimeDbService {
    private final FirebaseDatabase firebaseDatabase;

    public RealtimeDbService(FirebaseDatabase firebaseDatabase) {
        this.firebaseDatabase = firebaseDatabase;
    }

    public LiveAnimalDataResponse getLiveAnimalData(String animalId) {
        DatabaseReference ref = firebaseDatabase.getReference("animals").child(animalId);
        AtomicReference<DataSnapshot> snapshotRef = new AtomicReference<>();
        AtomicReference<DatabaseError> errorRef = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                snapshotRef.set(snapshot);
                latch.countDown();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                errorRef.set(error);
                latch.countDown();
            }
        });

        try {
            boolean ok = latch.await(5, TimeUnit.SECONDS);
            if (!ok) throw new IllegalArgumentException("realtime db timeout");
            if (errorRef.get() != null) throw new IllegalArgumentException("realtime db error");

            DataSnapshot snap = snapshotRef.get();
            if (snap == null || !snap.exists()) {
                throw new IllegalArgumentException("live data not found");
            }
            LiveAnimalDataResponse res = new LiveAnimalDataResponse();
            res.setAnimalId(animalId);
            res.setTemperature(readDouble(snap, "temperature"));
            res.setBloodPressure(readDouble(snap, "blood_pressure"));
            res.setSpo2(readDouble(snap, "spo2"));
            res.setBattery(readDouble(snap, "battery"));
            res.setLatitude(readDouble(snap, "latitude"));
            res.setLongitude(readDouble(snap, "longitude"));
            res.setTimestamp(readInstant(snap, "timestamp"));
            return res;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    public java.util.List<LiveAnimalDataResponse> getLiveDataForMultiple(java.util.List<String> animalIds) {
        java.util.List<LiveAnimalDataResponse> list = new java.util.ArrayList<>();
        if (animalIds == null) return list;
        for (String id : animalIds) {
            try {
                list.add(getLiveAnimalData(id));
            } catch (Exception ignored) {
            }
        }
        return list;
    }

    private static Double readDouble(DataSnapshot snap, String key) {
        Object v = snap.child(key).getValue();
        if (v == null) return null;
        if (v instanceof Number n) return n.doubleValue();
        try {
            return Double.parseDouble(String.valueOf(v));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Instant readInstant(DataSnapshot snap, String key) {
        Object v = snap.child(key).getValue();
        if (v == null) return Instant.now();
        if (v instanceof Number n) {
            long epoch = n.longValue();
            if (String.valueOf(epoch).length() <= 10) {
                return Instant.ofEpochSecond(epoch);
            }
            return Instant.ofEpochMilli(epoch);
        }
        String s = String.valueOf(v);
        try {
            return Instant.parse(s);
        } catch (Exception ignored) {
            return Instant.now();
        }
    }
}

