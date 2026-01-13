package com.kongju.backend.plcProductionLog.repository;

import com.kongju.backend.plcProductionLog.entiry.PlcProductionLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PlcProductionLogRepository extends JpaRepository<PlcProductionLogEntity, Long> {

    @Query("""
    select 
        function('date_format', p.timestamp, "%Y-%m-%d %H:%i") as time,
        sum(p.count)
    from PlcProductionLogEntity p    
    where p.timestamp >= :start
    group by function('date_format', p.timestamp, "%Y-%m-%d %H:%i")
    order by time
    """)
    List<Object[]> findProductionChart(@Param("start") LocalDateTime start);

    @Query("""
    select sum(p.count)
    from PlcProductionLogEntity p
    where function('DATE', p.timestamp) = :today
    """)
    Optional<Long> findTodayProduction(@Param("today") String today);

    // ✅ 반환 타입을 Object[]로 수정 (List<Object[]>가 아님!)
    @Query("""
    select 
        count(p),
        sum(case when p.isDefect = true then 1 else 0 end)
    from PlcProductionLogEntity p
    where function('DATE', p.timestamp) = :today
    """)
    Object[] findDefectStatsByDate(@Param("today") String today);

}
