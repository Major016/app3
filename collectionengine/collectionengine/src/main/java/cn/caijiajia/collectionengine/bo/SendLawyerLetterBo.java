package cn.caijiajia.collectionengine.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2021/11/15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendLawyerLetterBo {
    /**
     * 分页数
     */
    private Integer pageSize;

    /**
     * 批次号
     */
    private String batchNo;

    private int successCount;

    private int totalCount;

    private int needSendCount;
}
