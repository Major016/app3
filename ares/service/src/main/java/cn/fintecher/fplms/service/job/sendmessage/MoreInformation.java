package cn.fintecher.fplms.service.job.sendmessage;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MoreInformation {


    /**
     * 拨打时间
     */
    private Date callTime;

    /**
     * 通话时长
     */
    private String talkLength;

    private String uid;

    /**
     * 坐席userName
     */
    private String staffId;

    private String talkLengthSecond;

    private String userId;

    private String staffRealName;

    private String staffType;

    private Date beginTime;

    private Date endTime;

    private String ani;

    private String dnis;
    /**
     * 客户的手机号
     */
    private String phone;
    /**
     * 联系人Id
     */
    private Long contactId;

    /**
     * 类型
     */
    private String phoneType;
}
