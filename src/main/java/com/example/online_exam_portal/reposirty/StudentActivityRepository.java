
package com.example.online_exam_portal.reposirty;
import java.time.LocalDate;
import com.example.online_exam_portal.entity.StudentActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudentActivityRepository
        extends JpaRepository<StudentActivity, Long> {

    List<StudentActivity> findAllByOrderByEventTimeDesc();

    long countByEventType(String eventType);

    @Query("""
        SELECT COUNT(DISTINCT a.studentId)
        FROM StudentActivity a
        WHERE a.eventType = :eventType
    """)
    long countUniqueStudentsByEventType(
            @Param("eventType") String eventType);
    @Query("""
    SELECT a
    FROM StudentActivity a
    WHERE a.eventType = 'LOGIN'
    AND CAST(a.eventTime AS date) = :date
    ORDER BY a.eventTime DESC
""")
    List<StudentActivity> findAttendanceByDate(
            @Param("date") LocalDate date);

}
