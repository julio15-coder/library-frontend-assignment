package auca.ac.clinicsystem.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import auca.ac.clinicsystem.model.Appointment;
import auca.ac.clinicsystem.model.AppointmentStatus;
import auca.ac.clinicsystem.model.Doctor;
import auca.ac.clinicsystem.model.Patient;
import auca.ac.clinicsystem.repository.AppointmentRepository;
import auca.ac.clinicsystem.repository.DoctorRepository;
import auca.ac.clinicsystem.repository.PatientRepository;
import auca.ac.clinicsystem.repository.PrescriptionRepository;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepo;

    @Autowired
    private PatientRepository patientRepo;

    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private PrescriptionRepository prescriptionRepo;

    public String saveAppointment(Appointment appointment) {
        if (appointment.getDate() == null) {
            return "Date is required";
        }
        if (appointment.getDate().isBefore(LocalDate.now())) {
            return "Appointment date cannot be in the past";
        }
        if (appointment.getPatient() == null || appointment.getPatient().getId() == null) {
            return "Patient is required";
        }
        if (appointment.getDoctor() == null || appointment.getDoctor().getId() == null) {
            return "Doctor is required";
        }
        Patient patient = patientRepo.findById(appointment.getPatient().getId()).orElse(null);
        if (patient == null) {
            return "Patient not found";
        }
        Doctor doctor = doctorRepo.findById(appointment.getDoctor().getId()).orElse(null);
        if (doctor == null) {
            return "Doctor not found";
        }
        if (appointmentRepo.existsByDoctorIdAndDateAndStatusNot(
                doctor.getId(), appointment.getDate(), AppointmentStatus.CANCELLED)) {
            return "Doctor is already booked on that date";
        }
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointmentRepo.save(appointment);
        return "Appointment saved successfully";
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepo.findAll();
    }

    public Appointment getAppointmentById(UUID id) {
        return appointmentRepo.findById(id).orElse(null);
    }

    public String updateAppointment(UUID id, Appointment newData) {
        Appointment existing = appointmentRepo.findById(id).orElse(null);
        if (existing == null) {
            return "Appointment not found";
        }
        if (newData.getDate() == null) {
            return "Date is required";
        }
        if (newData.getPatient() == null || newData.getPatient().getId() == null) {
            return "Patient is required";
        }
        if (newData.getDoctor() == null || newData.getDoctor().getId() == null) {
            return "Doctor is required";
        }
        Patient patient = patientRepo.findById(newData.getPatient().getId()).orElse(null);
        if (patient == null) {
            return "Patient not found";
        }
        Doctor doctor = doctorRepo.findById(newData.getDoctor().getId()).orElse(null);
        if (doctor == null) {
            return "Doctor not found";
        }
        boolean moved = !existing.getDoctor().getId().equals(doctor.getId())
                || !existing.getDate().equals(newData.getDate());
        if (moved && appointmentRepo.existsByDoctorIdAndDateAndStatusNot(
                doctor.getId(), newData.getDate(), AppointmentStatus.CANCELLED)) {
            return "Doctor is already booked on that date";
        }
        existing.setDate(newData.getDate());
        existing.setReason(newData.getReason());
        existing.setPatient(patient);
        existing.setDoctor(doctor);
        appointmentRepo.save(existing);
        return "Appointment updated successfully";
    }

    public String deleteAppointment(UUID id) {
        if (!appointmentRepo.existsById(id)) {
            return "Appointment not found";
        }
        if (prescriptionRepo.existsByAppointmentId(id)) {
            return "That appointment has prescriptions, delete them first";
        }
        appointmentRepo.deleteById(id);
        return "Appointment deleted successfully";
    }

    public String changeStatus(UUID id, AppointmentStatus newStatus) {
        Appointment appointment = appointmentRepo.findById(id).orElse(null);
        if (appointment == null) {
            return "The appointment with that id does not exist";
        }
        AppointmentStatus current = appointment.getStatus();
        boolean allowed =
                (current == AppointmentStatus.SCHEDULED
                        && (newStatus == AppointmentStatus.CONFIRMED || newStatus == AppointmentStatus.CANCELLED))
                || (current == AppointmentStatus.CONFIRMED
                        && (newStatus == AppointmentStatus.COMPLETED || newStatus == AppointmentStatus.CANCELLED));
        if (!allowed) {
            return "Cannot change status from " + current + " to " + newStatus;
        }
        appointment.setStatus(newStatus);
        appointmentRepo.save(appointment);
        return "Appointment status updated successfully";
    }

    public String rescheduleAppointment(UUID id, LocalDate newDate) {
        Appointment appointment = appointmentRepo.findById(id).orElse(null);
        if (appointment == null) {
            return "The appointment with that id does not exist";
        }
        if (appointment.getStatus() == AppointmentStatus.COMPLETED
                || appointment.getStatus() == AppointmentStatus.CANCELLED) {
            return "A " + appointment.getStatus() + " appointment cannot be rescheduled";
        }
        if (newDate.isBefore(LocalDate.now())) {
            return "Appointment date cannot be in the past";
        }
        if (appointmentRepo.existsByDoctorIdAndDateAndStatusNotAndIdNot(
                appointment.getDoctor().getId(), newDate, AppointmentStatus.CANCELLED, id)) {
            return "Doctor is already booked on that date";
        }
        appointment.setDate(newDate);
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointmentRepo.save(appointment);
        return "Appointment rescheduled successfully";
    }

    public List<Appointment> getAppointmentsByStatus(AppointmentStatus status) {
        return appointmentRepo.findByStatusOrderByDateAsc(status);
    }

    public List<Appointment> getAppointmentsBetween(LocalDate start, LocalDate end) {
        return appointmentRepo.findByDateBetweenOrderByDateAsc(start, end);
    }

    public List<Appointment> getAppointmentsBySpecialization(String name) {
        return appointmentRepo.findBySpecializationName(name);
    }

    public List<Appointment> getDoctorAppointmentsByStatus(UUID doctorId, AppointmentStatus status) {
        return appointmentRepo.findByDoctorIdAndStatusOrderByDateAsc(doctorId, status);
    }

    public List<Object[]> getCountPerStatus() {
        return appointmentRepo.countAppointmentsPerStatus();
    }

    public Page<Appointment> getDoctorAppointmentPage(UUID doctorId, Pageable pageable) {
        return appointmentRepo.findByDoctorId(doctorId, pageable);
    }

    @Transactional
    public String cancelDoctorDay(UUID doctorId, LocalDate date) {
        int count = appointmentRepo.cancelDoctorDay(doctorId, date,
                AppointmentStatus.CANCELLED, AppointmentStatus.COMPLETED);
        return count + " appointments cancelled";
    }

    @Transactional
    public String deleteCancelledBefore(LocalDate date) {
        int count = appointmentRepo.deleteByStatusBefore(AppointmentStatus.CANCELLED, date);
        return count + " appointments deleted";
    }
}