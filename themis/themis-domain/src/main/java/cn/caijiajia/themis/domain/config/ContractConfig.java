package cn.caijiajia.themis.domain.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * The type Contract config.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /10/8
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractConfig {
    //债转模板
    private String debtTemplate = "FSZZXY";
    //债转批量
    private int debtBatchSize = 1000;
    //债转利息及从属权利
    private String debtRemark = "按照相关合同约定计算";
    //回购模板
    private String buyBackTemplate = "FSHGXY";
    //回执模板
    private String smsReceiptTemplate = "ZZDXHZ";
    //回执批量
    private int smsReceiptBatchSize = 1000;
    //回执协议参数key
    private String smsReceiptListKey = "smsList";
}
