package auca.ac.clinicsystem.controller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import auca.ac.clinicsystem.model.Prescription;
import auca.ac.clinicsystem.service.PrescriptionService;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionServ;

    @PostMapping("/save")
    public ResponseEntity<String> savePrescription(@RequestParam UUID appointmentId,
                                                   @RequestBody Prescription prescription) {
        return toResponse(prescriptionServ.savePrescription(appointmentId, prescription), HttpStatus.CREATED);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Prescription>> getAllPrescriptions() {
        return new ResponseEntity<>(prescriptionServ.getAllPrescriptions(), HttpStatus.OK);
    }

    @GetMapping("/stats/top-medicines")
    public ResponseEntity<List<Object[]>> getTopMedicines() {
        return new ResponseEntity<>(prescriptionServ.getTopMedicines(), HttpStatus.OK);
    }

    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<?> getPrescriptionsOfAppointment(@PathVariable UUID appointmentId) {
        Optional<List<Prescription>> prescriptions = prescriptionServ.getPrescriptionsOfAppointment(appointmentId);
        if (prescriptions.isEmpty()) {
            return new ResponseEntity<>("The appointment with that id does not exist", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(prescriptions.get(), HttpStatus.OK);
    }

    @GetMapping("/patient/{ssNumber}")
    public ResponseEntity<List<Prescription>> getPatientHistory(@PathVariable String ssNumber) {
        return new ResponseEntity<>(prescriptionServ.getPatientHistory(ssNumber), HttpStatus.OK);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<String> updatePrescription(@PathVariable UUID id,
                                                     @RequestBody Prescription prescription) {
        return toResponse(prescriptionServ.updatePrescription(id, prescription), HttpStatus.OK);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deletePrescription(@PathVariable UUID id) {
        return toResponse(prescriptionServ.deletePrescription(id), HttpStatus.OK);
    }

    private ResponseEntity<String> toResponse(String message, HttpStatus successStatus) {
        if (message.endsWith("successfully")) {
            return new ResponseEntity<>(message, successStatus);
        }
        if (message.endsWith("does not exist")) {
            return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(message, HttpStatus.BAD_REQUEST);
    }
}