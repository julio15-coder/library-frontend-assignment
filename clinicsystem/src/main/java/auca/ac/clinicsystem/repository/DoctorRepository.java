package auca.ac.clinicsystem.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import auca.ac.clinicsystem.model.Doctor;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, UUID> {

    boolean existsByOfficeId(UUID officeId);

    boolean existsByOfficeIdAndIdNot(UUID officeId, UUID doctorId);

    @Query("SELECT d FROM Doctor d JOIN d.specializations s WHERE LOWER(s.name) = LOWER(:name)")
    List<Doctor> findDoctorsBySpecialization(@Param("name") String name);

    @Query("SELECT d FROM Doctor d WHERE d.office IS NULL ORDER BY d.name ASC")
    List<Doctor> findDoctorsWithoutOffice();

    @Query("SELECT d FROM Doctor d "
         + "WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%')) "
         + "OR LOWER(d.phoneNumber) LIKE LOWER(CONCAT('%', :name, '%')) "
         + "ORDER BY d.name")
    List<Doctor> searchByName(@Param("name") String name);
}