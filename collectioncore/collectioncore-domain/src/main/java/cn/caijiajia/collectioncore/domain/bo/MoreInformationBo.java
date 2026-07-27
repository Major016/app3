package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author wdy
 * @date 2022-10-13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MoreInformationBo {

    private Date callTime;

    private String talkLengthSecond;

    private String uid;

    private String userId;

    private String staffRealName;

    private String staffType;

    private Date beginTime;

    private Date endTime;

    private String ani;

    private String dnis;
}
