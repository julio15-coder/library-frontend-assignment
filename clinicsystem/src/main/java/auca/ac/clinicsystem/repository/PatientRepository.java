package auca.ac.clinicsystem.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import auca.ac.clinicsystem.model.Patient;

@Repository
public interface PatientRepository extends JpaRepository<Patient, UUID> {

    Optional<Patient> findByPhoneNumber(String phoneNumber);

    Optional<Patient> findBySsNumber(String ssNumber);

    boolean existsBySsNumber(String ssNumber);

    boolean existsBySsNumberAndIdNot(String ssNumber, UUID id);

    List<Patient> findByNameContainingIgnoreCaseOrderByNameAsc(String name);

    @Query("SELECT DISTINCT a.patient FROM Appointment a WHERE a.doctor.id = :doctorId")
    List<Patient> findPatientsOfDoctor(@Param("doctorId") UUID doctorId);

    @Query("SELECT p FROM Appointment a JOIN a.patient p "
         + "GROUP BY p "
         + "HAVING COUNT(a) >= :min "
         + "ORDER BY COUNT(a) DESC")
    List<Patient> findFrequentPatients(@Param("min") long min);
}