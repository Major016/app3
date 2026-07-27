package cn.caijiajia.collectioncore.common.resp.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/14
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MobileAccountMainResponse {
    private int code;

    private MobileAccountResponse data;

    private String message;
}
