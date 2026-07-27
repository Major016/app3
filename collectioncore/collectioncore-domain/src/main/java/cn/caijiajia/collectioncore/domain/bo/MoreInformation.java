package cn.caijiajia.collectioncore.domain.bo;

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

    /**
     * 客户的手机号
     */
    private String phone;
    /**
     * 联系人Id
     */
    private Long contactId;
}
