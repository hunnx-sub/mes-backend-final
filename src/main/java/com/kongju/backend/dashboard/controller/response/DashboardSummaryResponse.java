package com.kongju.backend.dashboard.controller.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryResponse {

    private String equipmentStatus;   // RUN / STOP / ALARM
    private long todayProduction;     // 오늘 생산량
    private long activeAlarmCount;    // 활성 알람 수
    private double defectRate;        // 불량률
    private double avgHumidity;
}
