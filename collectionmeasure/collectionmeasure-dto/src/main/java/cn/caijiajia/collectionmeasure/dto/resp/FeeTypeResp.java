package cn.caijiajia.collectionmeasure.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author admin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeeTypeResp {

    private String feeCode;

    private String feeName;
}
