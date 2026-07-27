package cn.caijiajia.collectioncore.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/8/10 21:10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CancelResult {

    /*
     *外呼流水
     */
    private String bizSerial;

    /*
     *状态
     */
    private String status;
}
