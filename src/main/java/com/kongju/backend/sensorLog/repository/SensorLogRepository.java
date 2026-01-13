package com.kongju.backend.sensorLog.repository;

import com.kongju.backend.sensorLog.entiry.SensorLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SensorLogRepository extends JpaRepository<SensorLogEntity, Long> {

     Optional<SensorLogEntity> findTopByOrderByTimestampMsDesc();

    @Query("""
    select 
        function('date_format', s.timestamp, "%Y-%m-%d %H:%i") as time,
        avg(s.humidity)
    from SensorLogEntity s    
    where s.timestamp >= :start
    group by function('date_format', s.timestamp, "%Y-%m-%d %H:%i")
    order by time
    """)
    List<Object[]> findHumidityChart(@Param("start")LocalDateTime start);
}
