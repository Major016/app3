package cn.caijiajia.aresplus.dto.resp.deduct;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;

/**
 * 全量扣款响应
 *
 * @author shijianpeng
 */
@ApiModel(description = "全量扣款响应")
@Data
public class DeductBatchManualResp implements Serializable {
    private static final long serialVersionUID = -2169587392153433552L;
}
