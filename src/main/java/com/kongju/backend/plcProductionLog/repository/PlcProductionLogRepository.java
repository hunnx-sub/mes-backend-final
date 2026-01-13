package com.kongju.backend.plcProductionLog.repository;

import com.kongju.backend.plcProductionLog.entiry.PlcProductionLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PlcProductionLogRepository extends JpaRepository<PlcProductionLogEntity, Long> {

    /**
     * 생산량 차트 (분 단위)
     */
    @Query("""
    select 
        function('date_format', p.timestamp, '%Y-%m-%d %H:%i') as time,
        sum(p.count)
    from PlcProductionLogEntity p    
    where p.timestamp >= :start
    group by function('date_format', p.timestamp, '%Y-%m-%d %H:%i')
    order by time
    """)
    List<Object[]> findProductionChart(@Param("start") LocalDateTime start);

    /**
     * 오늘 생산량 합계
     */
    @Query("""
    select sum(p.count)
    from PlcProductionLogEntity p
    where function('date_format', p.timestamp, '%Y-%m-%d') = :today
    """)
    Optional<Long> findTodayProduction(@Param("today") String today);

    /**
     * 불량률 계산용
     * return[0] = 전체 생산 수량 (sum count)
     * return[1] = 불량 생산 수량 (sum count where isDefect)
     */
    @Query("""
    select 
        sum(p.count),
        sum(case when p.isDefect = true then p.count else 0 end)
    from PlcProductionLogEntity p
    where function('date_format', p.timestamp, '%Y-%m-%d') = :today
""")
    List<Object[]> findDefectRate(@Param("today") String today);
}