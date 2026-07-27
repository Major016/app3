package cn.caijiajia.collectionchannel.application.service.person.shuhe.feginclient.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 登陆日志
 *
 * @author shijianpeng
 */
@Data
public class LoginLogInfoVO implements Serializable {
    private static final long serialVersionUID = 8248556746032449011L;
    /**
     * uid
     */
    private String uid;
    /**
     * 时间
     */
    private Date rcdTim;
    /**
     * 自动采集的bs地址
     */
    private String lbsAdr1m;
    /**
     * 起始时间
     */
    private Date fstTim;
    /**
     * 结束时间
     */
    private Date endTim;
    /**
     * 近一个月bs登录地址
     */
    private String botAppLbs;
    /**
     * 近一个月登录总次数
     */
    private String cntLbs;
    /**
     * 统计次数
     */
    private String cntLad1m;
    /**
     * 是否触发借款页面
     */
    private String isLndPge;
    /**
     * 是否触发还款页面
     */
    private String isRepPge;
}
