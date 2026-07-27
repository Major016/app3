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
 * 客户投诉明细表(ComplainContent)实体类
 *
 * @author makejava
 * @since 2020-12-18 13:41:58
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "complain_content")
public class ComplainContent implements Serializable {
 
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
    * 注记或催记的id
    */
         
    @Column(name = "opr_id")
    private Long oprId;
     
    /**
    * 操作时间
    */
         
    @Column(name = "opr_tim")
    private Date oprTim;
     
    /**
    * 联系人号码
    */
         
    @Column(name = "cld_num")
    private String cldNum;
     
    /**
    * 联系人姓名
    */
         
    @Column(name = "ctt_nam")
    private String cttNam;
     
    /**
    * 联系人关系
    */
         
    @Column(name = "ctt_rtl")
    private String cttRtl;
     
    /**
    * 信息类型（注记或催记）
    */
         
    @Column(name = "rmk_typ")
    private String rmkTyp;
     
    /**
    * 信息内容
    */
         
    @Column(name = "rmk")
    private String rmk;
     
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