package cn.caijiajia.collection.datahub.domain;

import java.util.Date;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
 
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
 
/**
 * (CollectionFZxUidList202006)实体类
 *
 * @author makejava
 * @since 2020-06-11 11:43:57
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "collection_f_zx_uid_list_202006")
public class CollectionFZxUidList202006 implements Serializable {
 
    /**
    * etl_id
    */
    @Id
    @Column(name = "etl_id")
    private Integer etlId;
     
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