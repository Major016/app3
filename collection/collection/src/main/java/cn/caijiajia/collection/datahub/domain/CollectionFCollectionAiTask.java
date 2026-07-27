package cn.caijiajia.collection.datahub.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * (CollectionFCollectionAiTask)实体类
 *
 * @author makejava
 * @since 2021-01-26 14:52:28
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "collection_f_collection_ai_task")
public class CollectionFCollectionAiTask implements Serializable {

    /**
     * 自增编号
     */

    @Column(name = "etl_id")
    private Integer etlId;

    /**
     * 客户号
     */

    @Column(name = "cus_no")
    private String cusNo;

    /**
     * 订单号
     */

    @Column(name = "ord_no")
    private String ordNo;

    /**
     * 客户唯一标识
     */

    @Column(name = "uid")
    private String uid;

    /**
     * 客户本人姓名
     */

    @Column(name = "cus_nam")
    private String cusNam;

    /**
     * 本人手机号
     */

    @Column(name = "cus_phn_num")
    private String cusPhnNum;

    /**
     * 客户性别
     */

    @Column(name = "cus_gen")
    private String cusGen;

    /**
     * 身份证号
     */

    @Column(name = "cus_cer")
    private String cusCer;

    /**
     * 联系人姓名
     */

    @Column(name = "ctt_nam")
    private String cttNam;

    /**
     * 联系人电话
     */

    @Column(name = "ctt_phn_num")
    private String cttPhnNum;

    /**
     * 联系人关系 COMMON/CLOSE CLOSE - 紧急联系人 COMMON - 一般联系人
     */

    @Column(name = "ctt_rel")
    private String cttRel;

    /**
     * 逾期天数
     */

    @Column(name = "ovd_day")
    private Long ovdDay;

    /**
     * 案件创建时间
     */

    @Column(name = "rcd_tim")
    private Date rcdTim;

    /**
     * 推送日期戳
     */

    @Column(name = "day")
    private String day;

    /**
     * AI供应商
     */

    @Column(name = "src_cod")
    private String srcCod;

    /**
     * 服务类型  逾期/提醒
     */

    @Column(name = "srv_typ")
    private String srvTyp;

    /**
     * 创建时间
     */

    @Column(name = "etl_crt_tim")
    private Date etlCrtTim;

    /**
     * 更新时间
     */

    @Column(name = "etl_upd_tim")
    private Date etlUpdTim;


}