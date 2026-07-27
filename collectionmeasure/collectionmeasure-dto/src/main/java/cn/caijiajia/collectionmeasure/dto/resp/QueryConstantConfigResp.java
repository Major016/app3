package cn.caijiajia.collectionmeasure.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryConstantConfigResp {

    private String paramCode;

    private String paramName;

    private String paramValue;

}
