package com.kongju.backend.sensorLog.repository;

import com.kongju.backend.sensorLog.entiry.SensorLogEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SensorLogRepository extends JpaRepository<SensorLogEntity, Long> {

     /* ===============================
        1. 전체 설비 중 최신 센서 1건
        =============================== */
     Optional<SensorLogEntity> findTopByOrderByTimestampMsDesc();

     /* ===============================
        2. 특정 설비 최신 센서 1건
        (대시보드 우측 Latest Sensor)
        =============================== */
     Optional<SensorLogEntity> findTopByEquipmentIdOrderByTimestampMsDesc(
             String equipmentId
     );

     /* ===============================
        3. 습도 트렌드 (Line Chart)
        timestamp + humidity만 조회
        =============================== */
     @Query("""
        SELECT s.timestamp, s.humidity
        FROM SensorLogEntity s
        WHERE s.equipmentId = :equipmentId
        ORDER BY s.timestamp DESC
    """)
     List<Object[]> findHumidityTrend(
             @Param("equipmentId") String equipmentId,
             Pageable pageable
     );

     /* ===============================
        4. 최근 센서 데이터 N개
        (확장용: 온도/압력/진동)
        =============================== */
     List<SensorLogEntity> findByEquipmentIdOrderByTimestampDesc(
             String equipmentId,
             Pageable pageable
     );
}
