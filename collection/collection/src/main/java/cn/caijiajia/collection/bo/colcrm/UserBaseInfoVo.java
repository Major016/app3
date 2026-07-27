package cn.caijiajia.collection.bo.colcrm;

import cn.caijiajia.collection.common.serialzer.MobileLastSerializer;
import cn.caijiajia.collection.common.serialzer.MobileSerializer;
import cn.caijiajia.collection.common.serialzer.NewMobileLastSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author winter
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserBaseInfoVo {

    /**
     * 姓名
     */
    private String name;

    /**
     * 性别
     */
    private String gender;

    /**
     * 手机号
     */
    @JSONField(serializeUsing = NewMobileLastSerializer.class)
    private String mobile;

    /**
     * uid
     */
    private String uid;

    /**
     * uidList (多个 uid)
     */
    private List<String> uidList;

    /**
     * 注册时间
     */
    private String registerTime;

    /**
     * 进线类型
     */
    private String customerTags;

    /**
     * 登陆 app 版本号
     */
    private String appVersion;

    /**
     * 设备型号
     */
    private String deviceType;

    /**
     * 最近登陆时间
     */
    private String lastLoginTime;

    /**
     * 是否销户time
     */
    private Boolean close;

    /**
     * 销户时间
     */
    private String closeTime;

    /**
     * 销户流程状态
     */
    private String closeAccountStatus;

    /**
     * 禁呼状态
     */
    private String restrictStatus;

    /**
     * 禁呼开始日期：yyyy-MM-dd
     */
    private String restrictStartTime;

    /**
     * 禁呼截止日期：yyyy-MM-dd
     */
    private String restrictEndTime;

    /**
     * 是否可以提前结清 (true 为可以提前结清)
     */
    private Boolean earlySettlementFlag;

    /**
     * 是否实名 (true 为实名)
     */
    private String realNameFlag;

    /**
     * 假注册时间
     */
    private String fakeRegisterTime;
}
