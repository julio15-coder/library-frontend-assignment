package auca.ac.clinicsystem.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import auca.ac.clinicsystem.model.Appointment;
import auca.ac.clinicsystem.model.AppointmentStatus;
import auca.ac.clinicsystem.model.Patient;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    boolean existsByDoctorId(UUID doctorId);

    boolean existsByPatientId(UUID patientId);

    List<Appointment> findByPatient(Patient patient);

    List<Appointment> findByPatientId(UUID patientId);

    List<Appointment> findByPatientIdOrderByDateDesc(UUID patientId);

    long countByPatientId(UUID patientId);

    List<Appointment> findByPatientIdAndDoctorId(UUID patientId, UUID doctorId);

    @Query("SELECT a FROM Appointment a WHERE a.patient.id = :patientId")
    List<Appointment> getAppointmentsOfPatient(@Param("patientId") UUID patientId);

    List<Appointment> findByDoctorIdAndStatusOrderByDateAsc(UUID doctorId, AppointmentStatus status);

    List<Appointment> findByStatusOrderByDateAsc(AppointmentStatus status);

    List<Appointment> findByDateBetweenOrderByDateAsc(LocalDate start, LocalDate end);

    boolean existsByDoctorIdAndDateAndStatusNot(UUID doctorId, LocalDate date, AppointmentStatus status);

    boolean existsByDoctorIdAndDateAndStatusNotAndIdNot(UUID doctorId, LocalDate date,
                                                        AppointmentStatus status, UUID id);

    List<Appointment> findByDoctorIdAndDateAndStatusNot(UUID doctorId, LocalDate date, AppointmentStatus status);

    List<Appointment> findByPatientSsNumberAndDateGreaterThanEqualAndStatusInOrderByDateAsc(
            String ssNumber, LocalDate date, List<AppointmentStatus> statuses);

    long countByDate(LocalDate date);

    long countByStatus(AppointmentStatus status);

    @Query("SELECT a FROM Appointment a "
         + "JOIN a.doctor d "
         + "JOIN d.specializations s "
         + "WHERE s.name = :specializationName "
         + "ORDER BY a.date")
    List<Appointment> findBySpecializationName(@Param("specializationName") String specializationName);

    @Query("SELECT a.status, COUNT(a) FROM Appointment a GROUP BY a.status")
    List<Object[]> countAppointmentsPerStatus();

    @Query("SELECT d.name, COUNT(a) FROM Appointment a "
         + "JOIN a.doctor d "
         + "WHERE a.status = :status AND a.date BETWEEN :start AND :end "
         + "GROUP BY d.id, d.name "
         + "ORDER BY COUNT(a) DESC")
    List<Object[]> findDoctorWorkload(@Param("status") AppointmentStatus status,
                                      @Param("start") LocalDate start,
                                      @Param("end") LocalDate end);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Appointment a SET a.status = :cancelled "
         + "WHERE a.doctor.id = :doctorId AND a.date = :date AND a.status <> :completed")
    int cancelDoctorDay(@Param("doctorId") UUID doctorId,
                        @Param("date") LocalDate date,
                        @Param("cancelled") AppointmentStatus cancelled,
                        @Param("completed") AppointmentStatus completed);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM Appointment a WHERE a.status = :status AND a.date < :date")
    int deleteByStatusBefore(@Param("status") AppointmentStatus status,
                             @Param("date") LocalDate date);

    Page<Appointment> findByDoctorId(UUID doctorId, Pageable pageable);
}