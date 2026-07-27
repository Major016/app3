package cn.caijiajia.collection.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xiongzixuan
 * @date 2021/6/8 2:27 PM
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileMoveResp {

    private String code;

    private String message;

}
