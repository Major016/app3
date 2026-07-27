package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;


@Data
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class CycleQualityInvokeBo {

    private String sourceId;
    private String checkListId;
    private Long callbackLogId;
    private String cycleQualityTypeCode;


}
