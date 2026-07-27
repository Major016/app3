package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/8 12:55
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OperatorInfoRequestDto {

    /*
     *操作ip
     */
    private String operatorIp;

    /*
     *操作姓名
     */
    private String operatorName;


}
