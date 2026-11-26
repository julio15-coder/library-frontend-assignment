package auca.ac.clinicsystem.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import auca.ac.clinicsystem.model.Appointment;
import auca.ac.clinicsystem.model.AppointmentStatus;
import auca.ac.clinicsystem.model.Prescription;
import auca.ac.clinicsystem.repository.AppointmentRepository;
import auca.ac.clinicsystem.repository.PrescriptionRepository;

@Service
public class PrescriptionService {

    @Autowired
    private PrescriptionRepository prescriptionRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

    public String savePrescription(UUID appointmentId, Prescription prescription) {
        Appointment appointment = appointmentRepo.findById(appointmentId).orElse(null);
        if (appointment == null) {
            return "The appointment with that id does not exist";
        }
        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            return "Prescriptions are only for COMPLETED appointments";
        }
        prescription.setIssuedDate(LocalDate.now());
        prescription.setAppointment(appointment);
        prescriptionRepo.save(prescription);
        return "Prescription saved successfully";
    }

    public List<Prescription> getAllPrescriptions() {
        return prescriptionRepo.findAll();
    }

    public Optional<List<Prescription>> getPrescriptionsOfAppointment(UUID appointmentId) {
        Appointment appointment = appointmentRepo.findById(appointmentId).orElse(null);
        if (appointment == null) {
            return Optional.empty();
        }
        return Optional.of(prescriptionRepo.findByAppointment(appointment));
    }

    public List<Prescription> getPatientHistory(String ssNumber) {
        return prescriptionRepo.findPatientHistory(ssNumber);
    }

    public List<Object[]> getTopMedicines() {
        return prescriptionRepo.findTopMedicines();
    }

    public String updatePrescription(UUID id, Prescription newData) {
        Prescription existing = prescriptionRepo.findById(id).orElse(null);
        if (existing == null) {
            return "The prescription with that id does not exist";
        }
        existing.setMedicineName(newData.getMedicineName());
        existing.setDosage(newData.getDosage());
        existing.setDurationDays(newData.getDurationDays());
        prescriptionRepo.save(existing);
        return "Prescription updated successfully";
    }

    public String deletePrescription(UUID id) {
        if (!prescriptionRepo.existsById(id)) {
            return "The prescription with that id does not exist";
        }
        prescriptionRepo.deleteById(id);
        return "Prescription deleted successfully";
    }
}