package auca.ac.clinicsystem.service;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import auca.ac.clinicsystem.model.Office;
import auca.ac.clinicsystem.repository.DoctorRepository;
import auca.ac.clinicsystem.repository.OfficeRepository;

@Service
public class OfficeService {

    @Autowired
    private OfficeRepository officeRepo;

    @Autowired
    private DoctorRepository doctorRepo;

    public String saveOffice(Office office) {
        if (office.getRoomNumber() == null || office.getRoomNumber().isBlank()) {
            return "Room number is required";
        }
        if (officeRepo.existsByRoomNumber(office.getRoomNumber())) {
            return "Office already exists";
        }
        officeRepo.save(office);
        return "Office saved successfully";
    }

    public List<Office> getAllOffices() {
        return officeRepo.findAll();
    }

    public List<Office> getFreeOffices() {
        return officeRepo.findFreeOffices();
    }

    public Office getOfficeById(UUID id) {
        return officeRepo.findById(id).orElse(null);
    }

    public String updateOffice(UUID id, Office newData) {
        Office existing = officeRepo.findById(id).orElse(null);
        if (existing == null) {
            return "Office not found";
        }
        if (newData.getRoomNumber() == null || newData.getRoomNumber().isBlank()) {
            return "Room number is required";
        }
        if (officeRepo.existsByRoomNumberAndIdNot(newData.getRoomNumber(), id)) {
            return "Room number is already used by another office";
        }
        existing.setRoomNumber(newData.getRoomNumber());
        officeRepo.save(existing);
        return "Office updated successfully";
    }

    public String deleteOffice(UUID id) {
        if (!officeRepo.existsById(id)) {
            return "Office not found";
        }
        if (doctorRepo.existsByOfficeId(id)) {
            return "Office is assigned to a doctor and cannot be deleted";
        }
        officeRepo.deleteById(id);
        return "Office deleted successfully";
    }
}