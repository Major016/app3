package cn.fintecher.fplms.entity.domain;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @Description  
 * @Author  liang
 * @Date 2020-12-15 16:08:24 
 */
@Data
@Entity
@Table ( name ="plc_push_record")
@org.hibernate.annotations.Table(appliesTo = "plc_push_record",comment = "推送记录表")
public class PlcPushRecord  implements Serializable {

	private static final long serialVersionUID =  1985349177340518200L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
   	@Column(columnDefinition = "bigint(20) comment 'null'")
	private Long id;

	@ApiModelProperty("批次类型 日间DAY 日批NIGHT")
   	@Column(columnDefinition = "varchar(10) comment '批次类型 日间DAY 日批NIGHT'")
	private String batchType;

	@ApiModelProperty("批次类型 推送完成PUSH_FINISH 读取完成READ_FINISH")
   	@Column(columnDefinition = "varchar(10) comment '批次类型 推送完成PUSH_FINISH 读取完成READ_FINISH'")
	private String batchStatus;

	@ApiModelProperty("批次号")
   	@Column(columnDefinition = "varchar(25) comment '批次号'")
	private String batchNo;

	@ApiModelProperty("生成时间")
   	@Column(columnDefinition = "datetime comment '生成时间'")
	private Date createdTime;

   	@Column(columnDefinition = "datetime comment 'null'")
	private Date modifiedTime;

	@ApiModelProperty(value = "创建时间")
	@Column(columnDefinition = "datetime comment '创建时间'")
	private Date timeCreated;

	@ApiModelProperty(value = "修改时间")
	@Column(columnDefinition = "datetime comment '修改时间'")
	private Date timeModified;

	@Override
	public String toString() {
		return "{" +
					"id='" + id + '\'' +
					"batchType='" + batchType + '\'' +
					"batchStatus='" + batchStatus + '\'' +
					"batchNo='" + batchNo + '\'' +
					"createdTime='" + createdTime + '\'' +
					"modifiedTime='" + modifiedTime + '\'' +
				'}';
	}

}
