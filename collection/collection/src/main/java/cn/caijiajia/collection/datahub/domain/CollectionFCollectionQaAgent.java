package cn.caijiajia.collection.datahub.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * (CollectionQaAgent)实体类
 *
 * @author makejava
 * @since 2020-09-27 16:28:53
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "collection_f_collection_qa_agent")
public class CollectionFCollectionQaAgent implements Serializable {

    /**
     * 自增编号
     */
    @Id
    @Column(name = "etl_id")
    private Integer etlId;

    /**
     * 坐席编号
     */

    @Column(name = "agt_id")
    private String agtId;

    /**
     * 质检系统名称
     */

    @Column(name = "qa_sys_nam")
    private String qaSysNam;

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