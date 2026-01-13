package com.kongju.backend.plcProductionLog.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DefectRateResponseDto {

    @JsonProperty("total_count")
    private Long totalCount;

    @JsonProperty("defect_count")
    private Long defectCount;

    @JsonProperty("defect_rate")
    private Double defectRate;

    public DefectRateResponseDto(Long totalCount, Long defectCount) {
        this.totalCount = totalCount != null ? totalCount : 0L;
        this.defectCount = defectCount != null ? defectCount : 0L;
        this.defectRate = this.totalCount > 0 ?
                Math.round((this.defectCount * 100.0 / this.totalCount) * 10.0) / 10.0 : 0.0;
    }
}
