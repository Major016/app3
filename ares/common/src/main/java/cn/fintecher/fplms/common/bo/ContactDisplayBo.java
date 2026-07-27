package cn.fintecher.fplms.common.bo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

/**
 * contact_display_list
 */
@Data
public class ContactDisplayBo {
    private String uid;

    private String cus_no;

    private String user_name;

    private Integer cus_display_num;

    private Integer cus_display_flg;
    //联系人id
    private Long contact_id;
    //显示顺序
    private BigDecimal display_order_score;
    //社交关系
    private String social_relation;
    //联系方式关系
    private String contact_relation;
    //号码推荐度
    private Integer relation_tag_flag;
    //特征及资信信息
    private Map<String, String> phone_features;

    private Integer credit_data_flag;

    private Integer is_allow_call;

    private Integer is_self;
}
