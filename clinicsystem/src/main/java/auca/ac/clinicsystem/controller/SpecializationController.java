package auca.ac.clinicsystem.controller;

import java.util.List;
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
import org.springframework.web.bind.annotation.RestController;

import auca.ac.clinicsystem.model.Specialization;
import auca.ac.clinicsystem.service.SpecializationService;

@RestController
@RequestMapping("/api/specializations")
public class SpecializationController {

    @Autowired
    private SpecializationService specializationServ;

    @PostMapping("/save")
    public ResponseEntity<String> saveSpecialization(@RequestBody Specialization specialization) {
        return toResponse(specializationServ.saveSpecialization(specialization), HttpStatus.CREATED);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Specialization>> getAllSpecializations() {
        return new ResponseEntity<>(specializationServ.getAllSpecializations(), HttpStatus.OK);
    }

    @GetMapping("/unused")
    public ResponseEntity<List<Specialization>> getUnusedSpecializations() {
        return new ResponseEntity<>(specializationServ.getUnusedSpecializations(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSpecializationById(@PathVariable UUID id) {
        Specialization specialization = specializationServ.getSpecializationById(id);
        if (specialization == null) {
            return new ResponseEntity<>("Specialization not found", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(specialization, HttpStatus.OK);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<String> updateSpecialization(@PathVariable UUID id,
                                                       @RequestBody Specialization specialization) {
        return toResponse(specializationServ.updateSpecialization(id, specialization), HttpStatus.OK);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteSpecialization(@PathVariable UUID id) {
        return toResponse(specializationServ.deleteSpecialization(id), HttpStatus.OK);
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