package auca.ac.clinicsystem.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import auca.ac.clinicsystem.model.Appointment;
import auca.ac.clinicsystem.model.AppointmentStatus;
import auca.ac.clinicsystem.model.Patient;
import auca.ac.clinicsystem.repository.AppointmentRepository;
import auca.ac.clinicsystem.repository.DoctorRepository;
import auca.ac.clinicsystem.repository.PatientRepository;

@Service
public class PatientService {

    @Autowired
    private PatientRepository patientRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

    @Autowired
    private DoctorRepository doctorRepo;

    public String savePatient(Patient patient) {
        if (patient.getName() == null || patient.getName().isBlank()) {
            return "Name is required";
        }
        if (patient.getSsNumber() != null && patientRepo.existsBySsNumber(patient.getSsNumber())) {
            return "A patient with that ssNumber already exists";
        }
        patientRepo.save(patient);
        return "Patient saved successfully";
    }

    public List<Patient> getAllPatients() {
        return patientRepo.findAll();
    }

    public Patient getPatientById(UUID id) {
        return patientRepo.findById(id).orElse(null);
    }

    public String updatePatient(UUID id, Patient newData) {
        Patient existing = patientRepo.findById(id).orElse(null);
        if (existing == null) {
            return "Patient not found";
        }
        if (newData.getName() == null || newData.getName().isBlank()) {
            return "Name is required";
        }
        if (newData.getSsNumber() != null
                && patientRepo.existsBySsNumberAndIdNot(newData.getSsNumber(), id)) {
            return "A patient with that ssNumber already exists";
        }
        existing.setName(newData.getName());
        existing.setPhoneNumber(newData.getPhoneNumber());
        existing.setSsNumber(newData.getSsNumber());
        patientRepo.save(existing);
        return "Patient updated successfully";
    }

    public String deletePatient(UUID id) {
        if (!patientRepo.existsById(id)) {
            return "Patient not found";
        }
        if (appointmentRepo.existsByPatientId(id)) {
            return "Patient has appointments and cannot be deleted";
        }
        patientRepo.deleteById(id);
        return "Patient deleted successfully";
    }

    public List<Appointment> getPatientAppointments(UUID patientId) {
        Patient patient = patientRepo.findById(patientId).orElse(null);
        if (patient == null) {
            return null;
        }
        return appointmentRepo.findByPatient(patient);
    }

    public List<Patient> getPatientsByLastName(String lastName) {
        return patientRepo.findByNameContainingIgnoreCaseOrderByNameAsc(lastName);
    }

    public Optional<List<Patient>> getPatientsOfDoctor(UUID doctorId) {
        if (!doctorRepo.existsById(doctorId)) {
            return Optional.empty();
        }
        return Optional.of(patientRepo.findPatientsOfDoctor(doctorId));
    }

    public List<Patient> getFrequentPatients(long min) {
        return patientRepo.findFrequentPatients(min);
    }

    public Optional<List<Appointment>> getUpcomingAppointments(String ssNumber) {
        if (!patientRepo.existsBySsNumber(ssNumber)) {
            return Optional.empty();
        }
        return Optional.of(appointmentRepo.findByPatientSsNumberAndDateGreaterThanEqualAndStatusInOrderByDateAsc(
                ssNumber, LocalDate.now(),
                List.of(AppointmentStatus.SCHEDULED, AppointmentStatus.CONFIRMED)));
    }
}