package auca.ac.clinicsystem.service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import auca.ac.clinicsystem.model.Appointment;
import auca.ac.clinicsystem.model.AppointmentStatus;
import auca.ac.clinicsystem.model.Doctor;
import auca.ac.clinicsystem.model.Office;
import auca.ac.clinicsystem.model.Specialization;
import auca.ac.clinicsystem.repository.AppointmentRepository;
import auca.ac.clinicsystem.repository.DoctorRepository;
import auca.ac.clinicsystem.repository.OfficeRepository;
import auca.ac.clinicsystem.repository.SpecializationRepository;

@Service
public class DoctorService {

    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private OfficeRepository officeRepo;

    @Autowired
    private SpecializationRepository specializationRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

    public String saveDoctor(Doctor doctor) {
        if (doctor.getName() == null || doctor.getName().isBlank()) {
            return "Name is required";
        }

        if (doctor.getOffice() != null) {
            if (doctor.getOffice().getId() == null) {
                return "Office id is required";
            }
            Office office = officeRepo.findById(doctor.getOffice().getId()).orElse(null);
            if (office == null) {
                return "Office not found";
            }
            if (doctorRepo.existsByOfficeId(office.getId())) {
                return "Office is already assigned to another doctor";
            }
            doctor.setOffice(office);
        }

        String problem = loadSpecializations(doctor);
        if (problem != null) {
            return problem;
        }

        doctorRepo.save(doctor);
        return "Doctor saved successfully";
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepo.findAll();
    }

    public Doctor getDoctorById(UUID id) {
        return doctorRepo.findById(id).orElse(null);
    }

    public String updateDoctor(UUID id, Doctor newData) {
        Doctor existing = doctorRepo.findById(id).orElse(null);
        if (existing == null) {
            return "Doctor not found";
        }
        if (newData.getName() == null || newData.getName().isBlank()) {
            return "Name is required";
        }

        Office office = null;
        if (newData.getOffice() != null) {
            if (newData.getOffice().getId() == null) {
                return "Office id is required";
            }
            office = officeRepo.findById(newData.getOffice().getId()).orElse(null);
            if (office == null) {
                return "Office not found";
            }
            if (doctorRepo.existsByOfficeIdAndIdNot(office.getId(), id)) {
                return "Office is already assigned to another doctor";
            }
        }

        String problem = loadSpecializations(newData);
        if (problem != null) {
            return problem;
        }

        existing.setName(newData.getName());
        existing.setPhoneNumber(newData.getPhoneNumber());
        existing.setOffice(office);
        existing.setSpecializations(newData.getSpecializations());
        doctorRepo.save(existing);
        return "Doctor updated successfully";
    }

    public String deleteDoctor(UUID id) {
        if (!doctorRepo.existsById(id)) {
            return "Doctor not found";
        }
        if (appointmentRepo.existsByDoctorId(id)) {
            return "Doctor has appointments and cannot be deleted";
        }
        doctorRepo.deleteById(id);
        return "Doctor deleted successfully";
    }

    public List<Doctor> getDoctorsBySpecialization(String name) {
        return doctorRepo.findDoctorsBySpecialization(name);
    }

    public List<Doctor> getDoctorsWithoutOffice() {
        return doctorRepo.findDoctorsWithoutOffice();
    }

    @Transactional
    public String addSpecializationToDoctor(UUID doctorId, UUID specializationId) {
        Doctor doctor = doctorRepo.findById(doctorId).orElse(null);
        if (doctor == null) {
            return "The doctor with that id does not exist";
        }
        Specialization specialization = specializationRepo.findById(specializationId).orElse(null);
        if (specialization == null) {
            return "That specialization does not exist";
        }
        if (doctor.getSpecializations().contains(specialization)) {
            return "The doctor already has that specialization";
        }
        doctor.getSpecializations().add(specialization);
        doctorRepo.save(doctor);
        return "Specialization added to the doctor";
    }

    @Transactional
    public String removeSpecializationFromDoctor(UUID doctorId, UUID specializationId) {
        Doctor doctor = doctorRepo.findById(doctorId).orElse(null);
        if (doctor == null) {
            return "The doctor with that id does not exist";
        }
        Specialization specialization = specializationRepo.findById(specializationId).orElse(null);
        if (specialization == null) {
            return "That specialization does not exist";
        }
        if (!doctor.getSpecializations().contains(specialization)) {
            return "The doctor does not have that specialization";
        }
        doctor.getSpecializations().remove(specialization);
        doctorRepo.save(doctor);
        return "Specialization removed from the doctor";
    }

    @Transactional
    public String changeOffice(UUID doctorId, String officeNumber) {
        Doctor doctor = doctorRepo.findById(doctorId).orElse(null);
        if (doctor == null) {
            return "The doctor with that id does not exist";
        }
        Office office = officeRepo.findByRoomNumber(officeNumber).orElse(null);
        if (office == null) {
            return "The office with that office number does not exist";
        }
        if (doctorRepo.existsByOfficeIdAndIdNot(office.getId(), doctorId)) {
            return "That office is taken by other doctor";
        }
        doctor.setOffice(office);
        doctorRepo.save(doctor);
        return "Office changed successfully";
    }

    public Optional<List<Appointment>> getAgenda(UUID doctorId, LocalDate date) {
        if (!doctorRepo.existsById(doctorId)) {
            return Optional.empty();
        }
        return Optional.of(appointmentRepo.findByDoctorIdAndDateAndStatusNot(
                doctorId, date, AppointmentStatus.CANCELLED));
    }

    public List<Doctor> searchDoctors(String name) {
        return doctorRepo.searchByName(name);
    }

    public List<Object[]> getWorkload(LocalDate start, LocalDate end) {
        return appointmentRepo.findDoctorWorkload(AppointmentStatus.COMPLETED, start, end);
    }

    private String loadSpecializations(Doctor doctor) {
        Set<Specialization> loaded = new HashSet<>();
        if (doctor.getSpecializations() != null) {
            for (Specialization s : doctor.getSpecializations()) {
                if (s.getId() == null) {
                    return "Specialization id is required";
                }
                Specialization found = specializationRepo.findById(s.getId()).orElse(null);
                if (found == null) {
                    return "Specialization not found";
                }
                loaded.add(found);
            }
        }
        doctor.setSpecializations(loaded);
        return null;
    }
}