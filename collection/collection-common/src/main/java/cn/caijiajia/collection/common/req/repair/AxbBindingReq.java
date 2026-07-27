package cn.caijiajia.collection.common.req.repair;

import lombok.*;

/**
 * @author xun.wang
 * @description VerifyPhoneRepairReq
 * @date 2021/3/10 下午4:37
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AxbBindingReq {

    private String batchId;//必填修复批次号

    private String idCard;//必填待修复 sha256 加密身份证号
    private String unicomCustomerId;//必填脱敏后手机号码加密串，需要拨打的该手机号码
    private String seatNumber;//必填主叫号码，号码要求备案
    private String showNumber;//必填外显号，外显号要求在外显号池中（针对异网号码）
    private String telX;//必填虚拟小号，线下分配

}
