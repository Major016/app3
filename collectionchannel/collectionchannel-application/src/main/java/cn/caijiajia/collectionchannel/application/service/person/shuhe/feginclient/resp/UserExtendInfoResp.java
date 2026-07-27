package cn.caijiajia.collectionchannel.application.service.person.shuhe.feginclient.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * UserExtendInfoResp
 *
 * @author shijianpeng
 */
@Data
public class UserExtendInfoResp implements Serializable {
    private static final long serialVersionUID = 1871149422655040072L;
    private String heavyAuditPassTime;
    private String defaultDeductCardNo;
    private String defaultDeductCardBank;
    private String age;
    /**
     * 客户管制码
     */
    private String blockCode;
    private String epidemicRiskLevel;
    private String specialCapitalUpdateDoneStatus;
}
