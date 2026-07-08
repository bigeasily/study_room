package cn.study_room.repository;

import cn.study_room.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    @Query("SELECT b FROM Booking b WHERE b.room.id = :roomId " +
           "AND b.bookingDate = :date " +
           "AND b.status IN (1, 2, 5)")
    List<Booking> findOccupiedSeats(@Param("roomId") Long roomId,
                                    @Param("date") LocalDateTime date);

    @Query("SELECT b FROM Booking b WHERE b.student.id = :studentId " +
           "AND b.bookingDate = :date " +
           "AND b.status IN (1, 2, 5)")
    List<Booking> findStudentBookingByDate(@Param("studentId") Long studentId,
                                           @Param("date") LocalDateTime date);

    @Query("SELECT b FROM Booking b WHERE b.bookingDate = :date AND b.status = :status")
    List<Booking> findByDateAndStatus(@Param("date") LocalDateTime date,
                                       @Param("status") Integer status);

    @Query("SELECT b FROM Booking b WHERE b.bookingDate = :date AND b.status IN :statuses")
    List<Booking> findByDateAndStatusIn(@Param("date") LocalDateTime date,
                                        @Param("statuses") List<Integer> statuses);

    long countByStatus(Integer status);

    List<Booking> findByStatusAndLeaveTimeBefore(Integer status, LocalDateTime time);

    @Query("SELECT b FROM Booking b WHERE b.status IN (1, 2, 5) AND b.bookingDate = :date")
    List<Booking> findActiveByDate(@Param("date") LocalDateTime date);

    List<Booking> findAllByOrderByCreatedAtDesc();

    @Query("SELECT FUNCTION('DATE', b.createdAt) as d, COUNT(b) FROM Booking b " +
           "WHERE b.createdAt >= :since GROUP BY FUNCTION('DATE', b.createdAt) ORDER BY d")
    List<Object[]> countByDay(@Param("since") LocalDateTime since);

    @Query("SELECT b.room.name, COUNT(b) FROM Booking b GROUP BY b.room.name ORDER BY COUNT(b) DESC")
    List<Object[]> countByRoom();

    @Query("SELECT b.student.name, COUNT(b) FROM Booking b WHERE b.status = 3 " +
           "GROUP BY b.student.name ORDER BY COUNT(b) DESC")
    List<Object[]> countViolations();
}
