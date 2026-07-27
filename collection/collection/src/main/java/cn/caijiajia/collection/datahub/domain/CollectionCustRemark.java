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
 *
 * @author makejava
 * @since 2020-07-17 14:11:04
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "collection_f_collection_cust_remark_detail")
public class CollectionCustRemark implements Serializable {

    @Column(name = "etl_id")
    private Integer etlId;
    /**
     * 批次号
     */

    @Column(name = "bat_no")
    private String batNo;

    /**
     * 客户号
     */

    @Column(name = "cus_no")
    private String cusNo;

    /**
     * 客户uid
     */

    @Column(name = "uid")
    private String uid;


    @Column(name = "cat_key")
    private String catKey;


    @Column(name = "cat_val")
    private String catVal;


    @Column(name = "rmk_key")
    private String rmkKey;

    @Column(name = "rmk_val")
    private String rmkVal;

    @Column(name = "rcd_tim")
    private Date rcdTim;
    @Column(name = "day")
    private String day;

}