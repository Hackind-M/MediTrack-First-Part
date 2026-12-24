package com.meditrack.platform.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.UUID;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/api")
public class ApiController {

    private final JdbcTemplate jdbc;

    public ApiController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private UUID parseUuidOrNull(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(raw.trim());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    @PostMapping("/patients")
    public String addPatient(
            @RequestParam String fullName,
            @RequestParam String dateOfBirth,
            @RequestParam String phone,
            @RequestParam String gender) {
        LocalDate dob;
        try {
            dob = LocalDate.parse(dateOfBirth.trim());
        } catch (DateTimeParseException ex) {
            return "redirect:/patients?error=invalid_date";
        }
        try {
            jdbc.update(
                "INSERT INTO patients (full_name, date_of_birth, phone, gender) VALUES (?, ?, ?, ?)",
                fullName.trim(),
                dob,
                phone.trim(),
                gender.trim()
            );
            return "redirect:/patients?success=created";
        } catch (DataAccessException ex) {
            return "redirect:/patients?error=save_failed";
        }
    }

    @PostMapping("/doctors")
    public String addDoctor(
            @RequestParam String fullName,
            @RequestParam String specialization,
            @RequestParam String licenseNumber) {
        try {
            jdbc.update(
                "INSERT INTO doctors (full_name, specialization, license_number) VALUES (?, ?, ?)",
                fullName.trim(),
                specialization.trim(),
                licenseNumber.trim()
            );
            return "redirect:/doctors?success=created";
        } catch (DataAccessException ex) {
            return "redirect:/doctors?error=save_failed";
        }
    }

    @PostMapping("/appointments")
    public String bookAppointment(
            @RequestParam String patientId,
            @RequestParam String doctorId,
            @RequestParam String startTime,
            @RequestParam String priority) {
        UUID patientUuid = parseUuidOrNull(patientId);
        UUID doctorUuid = parseUuidOrNull(doctorId);
        if (patientUuid == null || doctorUuid == null) {
            return "redirect:/appointments?error=invalid_id";
        }
        OffsetDateTime slotTime;
        try {
            slotTime = LocalDateTime.parse(startTime.trim()).atOffset(ZoneOffset.UTC);
        } catch (DateTimeParseException ex) {
            return "redirect:/appointments?error=invalid_datetime";
        }
        try {
            Integer nextPos = jdbc.queryForObject(
                "SELECT COALESCE(MAX(queue_position), 0) + 1 FROM appointments WHERE status = 'WAITING'",
                Integer.class
            );
            jdbc.update(
                "INSERT INTO appointments (patient_id, doctor_id, slot_time, priority, queue_position) VALUES (?, ?, ?, ?, ?)",
                patientUuid,
                doctorUuid,
                slotTime,
                priority.trim(),
                nextPos == null ? 1 : nextPos
            );
            return "redirect:/appointments?success=booked";
        } catch (DataAccessException ex) {
            return "redirect:/appointments?error=booking_failed";
        }
    }

    @PostMapping("/appointments/{id}/cancel")
    public String cancelAppointment(@PathVariable String id) {
        UUID appointmentUuid = parseUuidOrNull(id);
        if (appointmentUuid == null) {
            return "redirect:/appointments?error=invalid_id";
        }
        try {
            jdbc.update(
                "UPDATE appointments SET status = 'CANCELLED' WHERE id = ?",
                appointmentUuid
            );
            return "redirect:/appointments?success=cancelled";
        } catch (DataAccessException ex) {
            return "redirect:/appointments?error=cancel_failed";
        }
    }

    @PostMapping("/triage")
    public String recordTriage(
            @RequestParam String appointmentId,
            @RequestParam String bloodPressure,
            @RequestParam String temperatureC,
            @RequestParam int pulseBpm,
            @RequestParam int spo2,
            @RequestParam(required = false, defaultValue = "") String allergies) {
        UUID appointmentUuid = parseUuidOrNull(appointmentId);
        if (appointmentUuid == null) {
            return "redirect:/triage?error=invalid_id";
        }
        BigDecimal temp;
        try {
            temp = new BigDecimal(temperatureC.trim());
        } catch (NumberFormatException ex) {
            return "redirect:/triage?error=invalid_temperature";
        }
        try {
            jdbc.update(
                "INSERT INTO triage_vitals (appointment_id, blood_pressure, temperature_c, pulse_bpm, spo2, allergies) VALUES (?, ?, ?, ?, ?, ?)",
                appointmentUuid,
                bloodPressure.trim(),
                temp,
                pulseBpm,
                spo2,
                allergies.trim()
            );
            return "redirect:/triage?success=saved";
        } catch (DataAccessException ex) {
            return "redirect:/triage?error=save_failed";
        }
    }

    @PostMapping("/records")
    public String createRecord(
            @RequestParam String patientId,
            @RequestParam String subjective,
            @RequestParam String objective,
            @RequestParam String assessment,
            @RequestParam String plan) {
        UUID patientUuid = parseUuidOrNull(patientId);
        if (patientUuid == null) {
            return "redirect:/records?error=invalid_id";
        }
        try {
            jdbc.update(
                "INSERT INTO medical_records (patient_id, subjective, objective, assessment, plan) VALUES (?, ?, ?, ?, ?)",
                patientUuid,
                subjective.trim(),
                objective.trim(),
                assessment.trim(),
                plan.trim()
            );
            return "redirect:/records?success=saved";
        } catch (DataAccessException ex) {
            return "redirect:/records?error=save_failed";
        }
    }

    @PostMapping("/records/addendum")
    public String addAddendum(
            @RequestParam String recordId,
            @RequestParam String note) {
        UUID recordUuid = parseUuidOrNull(recordId);
        if (recordUuid == null) {
            return "redirect:/records?error=invalid_id";
        }
        try {
            jdbc.update(
                "INSERT INTO record_addenda (record_id, note) VALUES (?, ?)",
                recordUuid,
                note.trim()
            );
            return "redirect:/records?success=addendum_saved";
        } catch (DataAccessException ex) {
            return "redirect:/records?error=save_failed";
        }
    }

    @PostMapping("/labs")
    public String orderLab(
            @RequestParam String patientId,
            @RequestParam String testName) {
        UUID patientUuid = parseUuidOrNull(patientId);
        if (patientUuid == null) {
            return "redirect:/lab?error=invalid_id";
        }
        try {
            jdbc.update(
                "INSERT INTO lab_orders (patient_id, test_name) VALUES (?, ?)",
                patientUuid,
                testName.trim()
            );
            return "redirect:/lab?success=ordered";
        } catch (DataAccessException ex) {
            return "redirect:/lab?error=save_failed";
        }
    }
}
