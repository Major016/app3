package cn.caijiajia.collection.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderAmountDTO {

    private Integer principal; // 本金
    private Integer orderAmount; // 总应还金额
    private Integer orderFee; // 总应还手续费
    private Integer orderInterest; // 总应还罚息
    private Integer orderWarrantyFee; // 总应还担保费
    private Integer orderLateFee; // 总应还滞纳金
    private Integer orderLeftPrincipal; // 总未还本金
    private Integer orderLeftAmount; // 总未还金额
    private Integer orderLeftFee; // 总未还手续费
    private Integer orderLeftInterest; // 总未还罚息
    private Integer orderLeftWarrantyFee; // 总未还担保费
    private Integer orderLeftLateFee; // 总未还滞纳金
    private int lendOrderSize; // 在借订单数量

}
