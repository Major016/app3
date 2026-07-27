package cn.caijiajia.collection.domain;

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
 * 客户投诉点表(ComplainPoint)实体类
 *
 * @author makejava
 * @since 2020-12-18 13:42:11
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "complain_point")
public class ComplainPoint implements Serializable {
 
    /**
    * 自动编号
    */
    @Id     
    @Column(name = "id")
    private Long id;
     
    /**
    * etl_id
    */
         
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
    * 投诉点
    */
         
    @Column(name = "cmp_pot")
    private String cmpPot;
     
    /**
    * 跑批时间
    */
         
    @Column(name = "rcd_tim")
    private Date rcdTim;
     
    /**
    *  
    */
         
    @Column(name = "day")
    private String day;
     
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
     
    /**
    * 创建时间
    */
         
    @Column(name = "created_at")
    private Date createdAt;
     
    /**
    * 修改时间
    */
         
    @Column(name = "updated_at")
    private Date updatedAt;
     
 
}