package auca.ac.clinicsystem.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import auca.ac.clinicsystem.model.Office;

@Repository
public interface OfficeRepository extends JpaRepository<Office, UUID> {

    boolean existsByRoomNumber(String roomNumber);

    boolean existsByRoomNumberAndIdNot(String roomNumber, UUID id);

    Optional<Office> findByRoomNumber(String roomNumber);

    @Query("SELECT o.roomNumber, COUNT(a) FROM Appointment a "
         + "JOIN a.doctor d JOIN d.office o "
         + "GROUP BY o.id, o.roomNumber "
         + "ORDER BY COUNT(a) DESC")
    List<Object[]> findOfficesByAppointmentCount();

    @Query("SELECT o FROM Office o "
         + "WHERE NOT EXISTS (SELECT d FROM Doctor d WHERE d.office = o) "
         + "ORDER BY o.roomNumber")
    List<Office> findFreeOffices();
}