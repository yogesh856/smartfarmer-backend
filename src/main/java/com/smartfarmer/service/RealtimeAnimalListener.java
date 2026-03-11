package com.smartfarmer.service;

import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.smartfarmer.model.Alert;
import com.smartfarmer.model.Animal;
import com.smartfarmer.model.AiReport;
import com.smartfarmer.model.Farmer;
import com.smartfarmer.model.HealthRecord;
import com.smartfarmer.model.Geofence;
import com.smartfarmer.repository.AlertRepository;
import com.smartfarmer.repository.AnimalRepository;
import com.smartfarmer.repository.HealthHistoryRepository;
import com.smartfarmer.repository.GeofenceRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.Map;

@Component
public class RealtimeAnimalListener {
    private final FirebaseDatabase firebaseDatabase;
    private final AnimalRepository animalRepository;
    private final HealthHistoryRepository healthHistoryRepository;
    private final AlertRepository alertRepository;
    private final GeofenceRepository geofenceRepository;
    private final FarmerService farmerService;
    private final FcmService fcmService;
    private final AiReportService aiReportService;
    private final PdfService pdfService;
    private final EmailService emailService;

    private final ConcurrentHashMap<String, Instant> lastGeofenceAlertAt = new ConcurrentHashMap<>();

    public RealtimeAnimalListener(
            FirebaseDatabase firebaseDatabase,
            AnimalRepository animalRepository,
            HealthHistoryRepository healthHistoryRepository,
            AlertRepository alertRepository,
            GeofenceRepository geofenceRepository,
            FarmerService farmerService,
            FcmService fcmService,
            AiReportService aiReportService,
            PdfService pdfService,
            EmailService emailService
    ) {
        this.firebaseDatabase = firebaseDatabase;
        this.animalRepository = animalRepository;
        this.healthHistoryRepository = healthHistoryRepository;
        this.alertRepository = alertRepository;
        this.geofenceRepository = geofenceRepository;
        this.farmerService = farmerService;
        this.fcmService = fcmService;
        this.aiReportService = aiReportService;
        this.pdfService = pdfService;
        this.emailService = emailService;
    }

    @PostConstruct
    public void start() {
        DatabaseReference ref = firebaseDatabase.getReference("animals");
        ref.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot snapshot, String previousChildName) {
                process(snapshot);
            }

            @Override
            public void onChildChanged(DataSnapshot snapshot, String previousChildName) {
                process(snapshot);
            }

            @Override
            public void onChildRemoved(DataSnapshot snapshot) {
            }

            @Override
            public void onChildMoved(DataSnapshot snapshot, String previousChildName) {
            }

            @Override
            public void onCancelled(DatabaseError error) {
            }
        });
    }

    private void process(DataSnapshot animalSnapshot) {
        String animalId = animalSnapshot.getKey();
        if (animalId == null || animalId.isBlank()) return;

        Animal animal = animalRepository.findById(animalId).orElse(null);
        if (animal == null || animal.getFarmerId() == null || animal.getFarmerId().isBlank()) return;

        HealthRecord record = new HealthRecord();
        record.setAnimalId(animalId);
        record.setFarmerId(animal.getFarmerId());
        record.setTemperature(readDouble(animalSnapshot, "temperature"));
        record.setBloodPressure(readDouble(animalSnapshot, "blood_pressure"));
        record.setSpo2(readDouble(animalSnapshot, "spo2"));
        record.setBattery(readDouble(animalSnapshot, "battery"));
        record.setLatitude(readDouble(animalSnapshot, "latitude"));
        record.setLongitude(readDouble(animalSnapshot, "longitude"));
        record.setTimestamp(readInstant(animalSnapshot, "timestamp"));

        healthHistoryRepository.create(record);

        Alert alert = buildAlertIfNeeded(animal, record);
        if (alert != null) {
            List<HealthRecord> trend = healthHistoryRepository.listRecentForAnimal(animalId, 7);
            alert.setTrendData(List.copyOf(trend));

            Farmer farmer = farmerService.getByIdOrThrow(animal.getFarmerId());
            AiReport report = null;
            if ("HEALTH".equalsIgnoreCase(alert.getAlertType())) {
                report = aiReportService.generateAndSave(farmer, animal, record, trend);
                // Best-effort: store AI-derived reason/suggestion inside alert too
                String aiText = report.getReport();
                String reason = extractLine(aiText, "Reason:");
                String suggestion = extractLine(aiText, "Suggestion:");
                if (reason != null && !reason.isBlank()) alert.setReason(reason);
                if (suggestion != null && !suggestion.isBlank()) alert.setSuggestion(suggestion);
            }

            alertRepository.create(alert);

            maybeSendPdfEmail(farmer, animal, alert, record, trend, report);
            sendPushIfPossible(farmer, animal, alert);
        }

        Alert geoAlert = buildGeofenceAlertIfNeeded(animal, record);
        if (geoAlert != null) {
            alertRepository.create(geoAlert);
            Farmer farmer = farmerService.getByIdOrThrow(animal.getFarmerId());
            maybeSendPdfEmail(farmer, animal, geoAlert, record, List.of(), null);
            sendPushIfPossible(farmer, animal, geoAlert);
        }
    }

    private void maybeSendPdfEmail(Farmer farmer, Animal animal, Alert alert, HealthRecord current, List<HealthRecord> trend, AiReport aiReport) {
        if (farmer.getEmail() == null || farmer.getEmail().isBlank()) return;
        if (Boolean.TRUE.equals(alert.getPdfSent())) return;

        try {
            byte[] pdf = pdfService.buildHealthAlertPdf(farmer, animal, alert, current, trend, aiReport);
            String subject = "Smart Farmer Alert - " + safe(alert.getAlertType()) + " - " + safe(animal.getName());
            String body = "Alert: " + safe(alert.getProblem()) + "\nReason: " + safe(alert.getReason()) + "\nSuggestion: " + safe(alert.getSuggestion());
            boolean sent = emailService.sendPdf(farmer.getEmail(), subject, body, pdf, "health-report-" + animal.getId() + ".pdf");
            if (sent) {
                alertRepository.markPdfSent(alert.getId(), Instant.now());
            }
        } catch (Exception ignored) {
        }
    }

    private static String safe(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    private Alert buildGeofenceAlertIfNeeded(Animal animal, HealthRecord r) {
        if (r.getLatitude() == null || r.getLongitude() == null) return null;
        Geofence g = geofenceRepository.findByAnimalId(animal.getId()).orElse(null);
        if (g == null) return null;
        if (g.getRadius() == null || g.getRadius() <= 0) return null;
        if (g.getCenterLat() == null || g.getCenterLng() == null) return null;

        double dist = haversineMeters(g.getCenterLat(), g.getCenterLng(), r.getLatitude(), r.getLongitude());
        if (dist <= g.getRadius()) return null;

        Instant now = Instant.now();
        Instant last = lastGeofenceAlertAt.get(animal.getId());
        if (last != null && last.isAfter(now.minus(5, ChronoUnit.MINUTES))) {
            return null;
        }
        lastGeofenceAlertAt.put(animal.getId(), now);

        Alert a = baseAlert(animal, now);
        a.setAlertType("GEOFENCE");
        a.setProblem("Safe zone crossed");
        a.setReason("Animal is outside the configured safe radius");
        a.setSuggestion("Please check live location and bring the animal back to the safe zone.");
        return a;
    }

    private static double haversineMeters(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371000.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private void sendPushIfPossible(Farmer farmer, Animal animal, Alert alert) {
        if (farmer.getFcmToken() == null || farmer.getFcmToken().isBlank()) return;

        String animalName = (animal.getName() == null || animal.getName().isBlank()) ? animal.getId() : animal.getName();
        String title;
        String body;
        if ("BATTERY_LOW".equalsIgnoreCase(alert.getAlertType())) {
            title = "Device Battery Low — " + animalName;
            body = "Battery low: please charge the device";
        } else if ("HEALTH".equalsIgnoreCase(alert.getAlertType())) {
            title = "Animal " + animalName + " — Health Problem Detected!";
            body = alert.getProblem() == null ? "Health issue detected" : alert.getProblem();
        } else {
            title = "Alert — " + animalName;
            body = alert.getProblem() == null ? "Alert detected" : alert.getProblem();
        }

        fcmService.sendToToken(
                farmer.getFcmToken(),
                title,
                body,
                Map.of(
                        "alertId", alert.getId() == null ? "" : alert.getId(),
                        "animalId", animal.getId(),
                        "alertType", alert.getAlertType() == null ? "" : alert.getAlertType()
                )
        );
    }

    private static String extractLine(String text, String prefix) {
        if (text == null) return null;
        int idx = text.indexOf(prefix);
        if (idx < 0) return null;
        int start = idx + prefix.length();
        int end = text.indexOf('\n', start);
        if (end < 0) end = text.length();
        return text.substring(start, end).trim();
    }

    private Alert buildAlertIfNeeded(Animal animal, HealthRecord r) {
        Instant now = Instant.now();

        if (r.getBattery() != null && r.getBattery() < 20.0) {
            Alert a = baseAlert(animal, now);
            a.setAlertType("BATTERY_LOW");
            a.setProblem("Battery low");
            a.setReason("Device battery is below 20%");
            a.setSuggestion("Please charge the device attached to the animal.");
            return a;
        }

        boolean tempBad = r.getTemperature() != null && isTemperatureAbnormal(animal.getType(), r.getTemperature());
        boolean spo2Bad = r.getSpo2() != null && r.getSpo2() < 95.0;

        if (tempBad || spo2Bad) {
            Alert a = baseAlert(animal, now);
            a.setAlertType("HEALTH");
            if (tempBad && spo2Bad) {
                a.setProblem("Abnormal temperature and SpO2");
                a.setReason("Temperature out of normal range and SpO2 below 95%");
            } else if (tempBad) {
                a.setProblem("Abnormal temperature");
                a.setReason("Temperature is out of normal range");
            } else {
                a.setProblem("Low SpO2");
                a.setReason("SpO2 is below 95%");
            }
            a.setSuggestion("Consider checking the animal and consult a vet if symptoms persist.");
            return a;
        }

        return null;
    }

    private Alert baseAlert(Animal animal, Instant now) {
        Alert a = new Alert();
        a.setAnimalId(animal.getId());
        a.setFarmerId(animal.getFarmerId());
        a.setIsRead(false);
        a.setPdfSent(false);
        a.setTimestamp(now);
        a.setAutoDeleteAt(now.plus(30, ChronoUnit.DAYS));
        return a;
    }

    private static boolean isTemperatureAbnormal(String type, double temperature) {
        String t = type == null ? "" : type.trim().toLowerCase();
        if (t.contains("goat") || t.contains("bakri") || t.contains("sheep") || t.contains("bhed")) {
            return temperature < 38.5 || temperature > 40.0;
        }
        // cow/buffalo default
        return temperature < 38.0 || temperature > 39.5;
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
            if (String.valueOf(epoch).length() <= 10) return Instant.ofEpochSecond(epoch);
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

