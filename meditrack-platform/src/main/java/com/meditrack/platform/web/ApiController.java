package com.meditrack.platform.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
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

    @PostMapping("/patients")
    public String addPatient(
            @RequestParam String fullName,
            @RequestParam String dateOfBirth,
            @RequestParam String phone,
            @RequestParam String gender) {
        jdbc.update(
            "INSERT INTO patients (full_name, date_of_birth, phone, gender) VALUES (?, ?, ?, ?)",
            fullName,
            LocalDate.parse(dateOfBirth),
            phone,
            gender
        );
        return "redirect:/patients";
    }

    @PostMapping("/doctors")
    public String addDoctor(
            @RequestParam String fullName,
            @RequestParam String specialization,
            @RequestParam String licenseNumber) {
        jdbc.update(
            "INSERT INTO doctors (full_name, specialization, license_number) VALUES (?, ?, ?)",
            fullName,
            specialization,
            licenseNumber
        );
        return "redirect:/doctors";
    }

    @PostMapping("/appointments")
    public String bookAppointment(
            @RequestParam String patientId,
            @RequestParam String doctorId,
            @RequestParam String startTime,
            @RequestParam String priority) {
        OffsetDateTime slotTime = LocalDateTime.parse(startTime).atOffset(ZoneOffset.UTC);
        Integer nextPos = jdbc.queryForObject(
            "SELECT COALESCE(MAX(queue_position), 0) + 1 FROM appointments WHERE status = 'WAITING'",
            Integer.class
        );
        jdbc.update(
            "INSERT INTO appointments (patient_id, doctor_id, slot_time, priority, queue_position) VALUES (?, ?, ?, ?, ?)",
            UUID.fromString(patientId),
            UUID.fromString(doctorId),
            slotTime,
            priority,
            nextPos == null ? 1 : nextPos
        );
        return "redirect:/appointments";
    }

    @PostMapping("/appointments/{id}/cancel")
    public String cancelAppointment(@PathVariable String id) {
        jdbc.update(
            "UPDATE appointments SET status = 'CANCELLED' WHERE id = ?",
            UUID.fromString(id)
        );
        return "redirect:/appointments";
    }

    @PostMapping("/triage")
    public String recordTriage(
            @RequestParam String appointmentId,
            @RequestParam String bloodPressure,
            @RequestParam String temperatureC,
            @RequestParam int pulseBpm,
            @RequestParam int spo2,
            @RequestParam(required = false, defaultValue = "") String allergies) {
        jdbc.update(
            "INSERT INTO triage_vitals (appointment_id, blood_pressure, temperature_c, pulse_bpm, spo2, allergies) VALUES (?, ?, ?, ?, ?, ?)",
            UUID.fromString(appointmentId),
            bloodPressure,
            new BigDecimal(temperatureC),
            pulseBpm,
            spo2,
            allergies
        );
        return "redirect:/triage";
    }

    @PostMapping("/records")
    public String createRecord(
            @RequestParam String patientId,
            @RequestParam String subjective,
            @RequestParam String objective,
            @RequestParam String assessment,
            @RequestParam String plan) {
        jdbc.update(
            "INSERT INTO medical_records (patient_id, subjective, objective, assessment, plan) VALUES (?, ?, ?, ?, ?)",
            UUID.fromString(patientId),
            subjective,
            objective,
            assessment,
            plan
        );
        return "redirect:/records";
    }

    @PostMapping("/records/addendum")
    public String addAddendum(
            @RequestParam String recordId,
            @RequestParam String note) {
        jdbc.update(
            "INSERT INTO record_addenda (record_id, note) VALUES (?, ?)",
            UUID.fromString(recordId),
            note
        );
        return "redirect:/records";
    }

    @PostMapping("/labs")
    public String orderLab(
            @RequestParam String patientId,
            @RequestParam String testName) {
        jdbc.update(
            "INSERT INTO lab_orders (patient_id, test_name) VALUES (?, ?)",
            UUID.fromString(patientId),
            testName
        );
        return "redirect:/lab";
    }
}
