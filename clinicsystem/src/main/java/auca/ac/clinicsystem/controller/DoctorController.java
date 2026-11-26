package auca.ac.clinicsystem.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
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
import auca.ac.clinicsystem.model.Doctor;
import auca.ac.clinicsystem.service.DoctorService;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    @Autowired
    private DoctorService doctorServ;

    @PostMapping("/save")
    public ResponseEntity<String> saveDoctor(@RequestBody Doctor doctor) {
        return toResponse(doctorServ.saveDoctor(doctor), HttpStatus.CREATED);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Doctor>> getAllDoctors() {
        return new ResponseEntity<>(doctorServ.getAllDoctors(), HttpStatus.OK);
    }

    @GetMapping("/by-specialization")
    public ResponseEntity<List<Doctor>> getDoctorsBySpecialization(@RequestParam String name) {
        return new ResponseEntity<>(doctorServ.getDoctorsBySpecialization(name), HttpStatus.OK);
    }

    @GetMapping("/without-office")
    public ResponseEntity<List<Doctor>> getDoctorsWithoutOffice() {
        return new ResponseEntity<>(doctorServ.getDoctorsWithoutOffice(), HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Doctor>> searchDoctors(@RequestParam String name) {
        return new ResponseEntity<>(doctorServ.searchDoctors(name), HttpStatus.OK);
    }

    @GetMapping("/workload")
    public ResponseEntity<List<Object[]>> getWorkload(@RequestParam String start,
                                                      @RequestParam String end) {
        return new ResponseEntity<>(
                doctorServ.getWorkload(LocalDate.parse(start), LocalDate.parse(end)), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDoctorById(@PathVariable UUID id) {
        Doctor doctor = doctorServ.getDoctorById(id);
        if (doctor == null) {
            return new ResponseEntity<>("Doctor not found", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(doctor, HttpStatus.OK);
    }

    @GetMapping("/{doctorId}/agenda")
    public ResponseEntity<?> getAgenda(@PathVariable UUID doctorId, @RequestParam String date) {
        Optional<List<Appointment>> agenda = doctorServ.getAgenda(doctorId, LocalDate.parse(date));
        if (agenda.isEmpty()) {
            return new ResponseEntity<>("The doctor with that id does not exist", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(agenda.get(), HttpStatus.OK);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<String> updateDoctor(@PathVariable UUID id, @RequestBody Doctor doctor) {
        return toResponse(doctorServ.updateDoctor(id, doctor), HttpStatus.OK);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteDoctor(@PathVariable UUID id) {
        return toResponse(doctorServ.deleteDoctor(id), HttpStatus.OK);
    }

    @PutMapping("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<String> addSpecialization(@PathVariable UUID doctorId,
                                                    @PathVariable UUID specializationId) {
        String message = doctorServ.addSpecializationToDoctor(doctorId, specializationId);
        return toMessageResponse(message, "Specialization added to the doctor");
    }

    @DeleteMapping("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<String> removeSpecialization(@PathVariable UUID doctorId,
                                                       @PathVariable UUID specializationId) {
        String message = doctorServ.removeSpecializationFromDoctor(doctorId, specializationId);
        return toMessageResponse(message, "Specialization removed from the doctor");
    }

    @PatchMapping("/{doctorId}/office")
    public ResponseEntity<String> changeOffice(@PathVariable UUID doctorId,
                                               @RequestParam String officeNumber) {
        String message = doctorServ.changeOffice(doctorId, officeNumber);
        return toMessageResponse(message, "Office changed successfully");
    }

    private ResponseEntity<String> toMessageResponse(String message, String successMessage) {
        if (message.equals(successMessage)) {
            return new ResponseEntity<>(message, HttpStatus.OK);
        }
        if (message.endsWith("does not exist")) {
            return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(message, HttpStatus.CONFLICT);
    }

    private ResponseEntity<String> toResponse(String message, HttpStatus successStatus) {
        if (message.endsWith("successfully")) {
            return new ResponseEntity<>(message, successStatus);
        }
        if (message.endsWith("not found")) {
            return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
        }
        if (message.endsWith("required")) {
            return new ResponseEntity<>(message, HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>(message, HttpStatus.CONFLICT);
    }
}