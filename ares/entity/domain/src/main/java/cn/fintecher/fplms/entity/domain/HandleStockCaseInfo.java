package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/**  试跑 - 经办名下存量案件信息
 * @Author: chenyuhu
 * @Date: 2021/7/14 11:09
 * @Description:
 */
@Data
@Entity
@Table(name = "plc_handle_stock_case_info")
@org.hibernate.annotations.Table(appliesTo = "plc_handle_stock_case_info",comment = "经办名下存量案件信息")
public class HandleStockCaseInfo {

    @Id
    @ApiModelProperty("主键ID")
    @Column(columnDefinition = "bigint(20) comment '主键ID'")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "bigint(20) comment '经办ID'")
    private Long userId;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = " decimal(18,6) DEFAULT NULL COMMENT '存量案件逾期总金额")
    private BigDecimal stockOverdueMoney;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @Column(columnDefinition = "datetime comment '更新时间'")
    private Date updatedAt;

}
