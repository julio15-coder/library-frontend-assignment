package auca.ac.clinicsystem.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import auca.ac.clinicsystem.model.Appointment;
import auca.ac.clinicsystem.model.AppointmentStatus;
import auca.ac.clinicsystem.service.AppointmentService;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentServ;

    @PostMapping("/save")
    public ResponseEntity<String> saveAppointment(@RequestBody Appointment appointment) {
        return toResponse(appointmentServ.saveAppointment(appointment), HttpStatus.CREATED);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Appointment>> getAllAppointments() {
        return new ResponseEntity<>(appointmentServ.getAllAppointments(), HttpStatus.OK);
    }

    @GetMapping("/by-status")
    public ResponseEntity<List<Appointment>> getByStatus(@RequestParam AppointmentStatus status) {
        return new ResponseEntity<>(appointmentServ.getAppointmentsByStatus(status), HttpStatus.OK);
    }

    @GetMapping("/between")
    public ResponseEntity<List<Appointment>> getBetween(@RequestParam String start,
                                                        @RequestParam String end) {
        LocalDate startDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);
        return new ResponseEntity<>(appointmentServ.getAppointmentsBetween(startDate, endDate), HttpStatus.OK);
    }

    @GetMapping("/by-specialization")
    public ResponseEntity<List<Appointment>> getBySpecialization(@RequestParam String name) {
        return new ResponseEntity<>(appointmentServ.getAppointmentsBySpecialization(name), HttpStatus.OK);
    }

    @GetMapping("/stats/by-status")
    public ResponseEntity<List<Object[]>> getCountPerStatus() {
        return new ResponseEntity<>(appointmentServ.getCountPerStatus(), HttpStatus.OK);
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<Appointment>> getDoctorAppointmentsByStatus(@PathVariable UUID doctorId,
                                                                           @RequestParam AppointmentStatus status) {
        return new ResponseEntity<>(appointmentServ.getDoctorAppointmentsByStatus(doctorId, status), HttpStatus.OK);
    }

    @GetMapping("/doctor/{doctorId}/page")
    public ResponseEntity<Page<Appointment>> getDoctorAppointmentPage(@PathVariable UUID doctorId,
                                                                      @RequestParam int page,
                                                                      @RequestParam int size,
                                                                      @RequestParam String sort) {
        String[] parts = sort.split(",");
        Sort.Direction direction = parts.length > 1
                ? Sort.Direction.fromString(parts[1])
                : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, parts[0]));
        return new ResponseEntity<>(appointmentServ.getDoctorAppointmentPage(doctorId, pageable), HttpStatus.OK);
    }

    @PatchMapping("/cancel-day")
    public ResponseEntity<String> cancelDoctorDay(@RequestParam UUID doctorId, @RequestParam String date) {
        return new ResponseEntity<>(appointmentServ.cancelDoctorDay(doctorId, LocalDate.parse(date)), HttpStatus.OK);
    }

    @DeleteMapping("/cancelled-before")
    public ResponseEntity<String> deleteCancelledBefore(@RequestParam String date) {
        return new ResponseEntity<>(appointmentServ.deleteCancelledBefore(LocalDate.parse(date)), HttpStatus.OK);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<String> changeStatus(@PathVariable UUID id,
                                               @RequestParam AppointmentStatus status) {
        return toResponse(appointmentServ.changeStatus(id, status), HttpStatus.OK);
    }

    @PatchMapping("/{id}/reschedule")
    public ResponseEntity<String> reschedule(@PathVariable UUID id,
                                             @RequestParam String newDate) {
        return toResponse(appointmentServ.rescheduleAppointment(id, LocalDate.parse(newDate)), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getAppointmentById(@PathVariable UUID id) {
        Appointment appointment = appointmentServ.getAppointmentById(id);
        if (appointment == null) {
            return new ResponseEntity<>("Appointment not found", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(appointment, HttpStatus.OK);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<String> updateAppointment(@PathVariable UUID id,
                                                    @RequestBody Appointment appointment) {
        return toResponse(appointmentServ.updateAppointment(id, appointment), HttpStatus.OK);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteAppointment(@PathVariable UUID id) {
        return toResponse(appointmentServ.deleteAppointment(id), HttpStatus.OK);
    }

    private ResponseEntity<String> toResponse(String message, HttpStatus successStatus) {
        if (message.endsWith("successfully")) {
            return new ResponseEntity<>(message, successStatus);
        }
        if (message.endsWith("not found") || message.endsWith("does not exist")) {
            return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
        }
        if (message.endsWith("required")
                || message.endsWith("cannot be in the past")
                || message.endsWith("cannot be rescheduled")
                || message.startsWith("Cannot change status")) {
            return new ResponseEntity<>(message, HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>(message, HttpStatus.CONFLICT);
    }
}