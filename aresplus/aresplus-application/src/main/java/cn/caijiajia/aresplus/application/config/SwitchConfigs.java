package cn.caijiajia.aresplus.application.config;

import cn.caijiajia.aresplus.dto.enums.CaseSwitchTypeEnum;
import cn.caijiajia.switchs.starter.annotation.SwitchConf;
import cn.caijiajia.switchs.starter.annotation.SwitchElement;
import lombok.Getter;

/**
 * 开关配置
 */
@SwitchConf
@Getter
public class SwitchConfigs {
    /**
     * 发短信
     */
    @SwitchElement (name = "aresplus_sms_send_switch")
    public Integer aresSmsSendSwitch = 0;
    /**
     * 拨打电话
     */
    @SwitchElement (name = "aresplus_call_red_switch")
    public Integer aresCallRedSwitch = 0;
    /**
     * 短信策略开关
     */
    @SwitchElement(name = "aresPlus_sms_strategy_switch")
    public String aresPlusSmsStrategySwitch = CaseSwitchTypeEnum.CLOSE.getCode();
    /**
     * 减免数据权限开关
     */
    @SwitchElement (name = "aresplus_reduction_data_auth_switch")
    public Integer aresReductionDataAuthSwitch = 0;
    /**
     * 电话权限开关
     */
    @SwitchElement (name = "ares_phone_auth_control")
    private Integer aresPhoneAuthControl=0;

    @SwitchElement(name = "work_order_refuse_switch")
    private Integer workOrderRefuseSwitch = 1;
    /**
     * 显示号码策略开关
     */
    @SwitchElement(name = "show_number_strategy_switch")
    private Integer showNumberStrategySwitch = 0;

    /**
     * 查询微信好友状态开关 0 打开，1关闭
     */
    @SwitchElement(name = "ares_query_wechat_friend_status_switch")
    private Integer queryWechatFriendStatusSwitch = 0;

    /**
     * ares调用aresplus接口使用userModel的新老开关
     */
    @SwitchElement(name = "ares_user_model_switch")
    private Integer aresUserModelSwitch=0;

    /**
     * workPhoneCallRecordSwitch
     * 0 ares 1 aresplus
     */
    @SwitchElement(name = "work_phone_call_record_switch")
    private Integer workPhoneCallRecordSwitch = 0;
    /**
     * Es查询总开关
     * 0-关，1-开
     */
    @SwitchElement(name = "aresplus_es_switch")
    private Integer esSwitch = 1;
}
