package cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.persistence.Table;
import java.util.Date;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/12
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Table(name = "t_pc_wechat_friend")
public class PcWechatFriend {

    private String wechatFriendId;

    private String tenantId;

    private String wechatAccountId;

    private String wechatId;

    private String alias;

    private String conRemark;

    private String nickName;

    private String pyInitial;

    private String quanPin;

    private String avatar;

    private int gender;

    private String region;

    private String entyptUsername;

    private int addFrom;

    private String phone;

    private String md5Phone;

    private String labelList;

    private String wechatLabelIds;

    private String signature;

    private boolean isDeleted;

    private Date deleteDate;

    private String accountId;

    private String extendFields;

    private String country;

    private String province;

    private String city;

    private String sourceWechatId;

    private String thirdParty;

    private String groupId;

    private boolean isPassed;

    private Date passTime;

    private String desc;

    private String additionalPicture;

    private String config;

    private String extra;
}
