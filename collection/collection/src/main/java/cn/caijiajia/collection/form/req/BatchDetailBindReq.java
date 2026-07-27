package cn.caijiajia.collection.form.req;

import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author xun.wang
 * @description BatchDetailBindReq
 * @date 2021/3/11 上午11:31
 */
@Data
@NoArgsConstructor
public class BatchDetailBindReq {
    @NotNull(message = "批次名单id不能为空")
    private Long batchId;//批次名单id	是
    @NotNull(message = "虚拟号id不能为空")
    private Long virtualId;//虚拟号id	是
    @NotBlank(message = "修复号码不能为空")
    private String repairNo;//修复号码	是

}
