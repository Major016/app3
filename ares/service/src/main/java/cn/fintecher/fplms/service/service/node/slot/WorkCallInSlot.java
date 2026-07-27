package cn.fintecher.fplms.service.service.node.slot;

import cn.fintecher.fplms.entity.managentment.User;
import com.yomahub.liteflow.entity.data.AbsSlot;
import lombok.Data;

@Data
public class WorkCallInSlot extends AbsSlot {
    /**
     * 客户号
     */
    private String caseNumber;

    /**
     * 主催
     */
    private Long currentCollectorId;
    /**
     * 协催
     */
    private Long assistCollectorId;
    /**
     * 三方号码
     */
    private boolean thirdMobile;

    /**
     * 持卡人
     */
    private User user;
    /**
     * 号码库id
     */
    private Long contId;
    /**
     * 号码库联系人名字
     */
    private String contName;
    /**
     * 号码库关系
     */
    private String contRelate;
    /**
     * 消息参数
     */
    private String msgParam;

    /**
     * 当前卡槽手机号（完整号码）
     */
    private String currentSimPhone;

    /**
     * 当前卡槽SIM卡尾号(后四位)
     */
    private String simPhoneTail;
}
