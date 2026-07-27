package cn.caijiajia.collection.common.req.amque;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author xiongzixuan.
 * @date 2021/4/2.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryUserCreditReq {
    /**
     * uid
     */
    private String uid;
    /**
     * 用户姓名
     */
    private String username;
    /**
     * 客户端ip
     */
    private String clientip;
    /**
     * 逾期天数
     */
    private Integer overdueDays;
}
