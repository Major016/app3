package cn.caijiajia.themis.dto.resp.asset;

import cn.caijiajia.themis.dto.vo.law.SmsTemplateVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * AssetSendMultipleCaseSmsCountResp
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(value = "AssetSendMultipleCaseSmsCountResp", description = "案件批量发送短信统计响应")
public class AssetSendMultipleCaseSmsCountResp extends AssetCaseCountResp {
    private static final long serialVersionUID = 8605514153495998407L;
    @ApiModelProperty("短信模板")
    private List<SmsTemplateVO> smsTemplates;
}
