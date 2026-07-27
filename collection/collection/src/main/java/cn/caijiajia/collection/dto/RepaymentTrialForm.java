package cn.caijiajia.collection.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by heshuyuan on 17/2/10.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RepaymentTrialForm {
    private String customerNo;
    private String identificationNo;
    private String mobile;
    private String orderNo;
    private String exceedStatus;
    private String businessType;
    private String trialDate;
    private String calType;
    private String uid;
    private Integer calStage;
    private String channel;
    private String companyBody;

}
