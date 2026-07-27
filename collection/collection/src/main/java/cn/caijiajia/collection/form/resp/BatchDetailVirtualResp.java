package cn.caijiajia.collection.form.resp;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xun.wang
 * @description BatchDetailVirtualResp
 * @date 2021/3/11 上午11:22
 */
@Data
@NoArgsConstructor
public class BatchDetailVirtualResp {
    private Long virtualId;//虚拟号id
    private String repairNo;//修复号码
    private String virtualNo;//虚拟号码
    private String showNo;//显示号码
    private int status=0;//状态
}
