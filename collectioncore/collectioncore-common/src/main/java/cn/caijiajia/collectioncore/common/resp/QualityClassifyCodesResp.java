package cn.caijiajia.collectioncore.common.resp;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author wdy
 * @date 2022-07-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "QualityClassifyCodesResp")
public class QualityClassifyCodesResp {

   private List<String> classifyCodes;

   private Integer isQuery=0;
}
