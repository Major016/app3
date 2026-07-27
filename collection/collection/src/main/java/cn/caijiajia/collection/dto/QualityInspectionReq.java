package cn.caijiajia.collection.dto;

import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class QualityInspectionReq {
    /**
     * 质检结果主体
     */
    @Valid
    @NotNull(message = "qualityInspectionMainDTO not null")
    private QualityInspectionMainDTO qualityInspectionMainDTO;
    /**
     * 质检明细列表
     */
//    @Valid
//    @NotEmpty(message = "qualityInspectionDtlDTOList not null")
    private List<QualityInspectionDtlDTO> qualityInspectionDtlDTOList;
}
