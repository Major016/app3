package cn.caijiajia.collection.common.resp.repair;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xun.wang
 * @description VerifyPhoneRepairReq
 * @date 2021/3/10 下午4:37
 */
@Data
@NoArgsConstructor
public class AxbBindingResp {

    private String bindId;//必填修复批次号
    private String telX;//必填虚拟小号，线下分配

}
