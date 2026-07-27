package cn.caijiajia.collectionengine.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PredictCallDto {

    /**
     * 批次号
     */
    String batchNo;

    /**
     * id
     */
    String id;

}
