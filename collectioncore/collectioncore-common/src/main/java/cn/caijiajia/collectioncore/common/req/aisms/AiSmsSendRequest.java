package cn.caijiajia.collectioncore.common.req.aisms;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import java.util.Map;

/**
 * 交互式短信发送触发接口请求实体
 * @author liuxiang2640
 * @date 2024/4/24
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiSmsSendRequest", description = "交互式短信发送触发接口请求实体")
public class AiSmsSendRequest {
    /**
     * 上游触发来源系统，（AI_SYSTEM:AI外呼系统、BIZ_PLAN_SYSTEM经营计划、ARES...）
     */
    @NotBlank(message = "systemSource触发来源系统不能为空")
    @Length(max = 50)
    private String systemSource;

    /**
     * 交互式短信平台的短信策略code
     */
    @NotBlank(message = "strategyTemplateCode短信策略code不能为空")
    @Length(max = 50)
    private String strategyTemplateCode;
    /**
     * uid
     */
    @NotBlank(message = "uid不能为空")
    @Length(max = 50)
    private String uid;
    /**
     * 通知中心短信模板code；该参数透传到交互式短信经营计划；如果不为空，那么在交互式短信发送开场白使用该短信模板
     */
    private String templateCode;
    /**
     * 短信模板中占位符参数；该参数透传到交互式短信经营计划；如果不为空，那么在交互式短信发送开场白使用该短信模板参数
     */
    private Map<String,Object> smsContentParam;

    /**
     * 手机号上游传的话使用上游传的 （贷后ares是传的），不传则通uid和交互式短信策略模板中配置的联系人类型去查客户中心取手机号码
     */
    private String phone;
    /**
     * 发送对象code	上游业务透传，传什么存什么
     */
    @Length(max = 50)
    private String sendTargetCode;
    /**
     * 发送对象中文名称	上游业务透传，传什么存什么
     */
    @Length(max = 50)
    private String sendTargetName;
    /**
     * operator 短信操作人	否	业务透传，传什么存什么
     */
    @Length(max = 50)
    private String operator;


}
