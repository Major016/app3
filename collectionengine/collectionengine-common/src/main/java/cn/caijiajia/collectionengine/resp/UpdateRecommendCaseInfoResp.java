package cn.caijiajia.collectionengine.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/12/13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRecommendCaseInfoResp {
    private int code;

    private String message;

    private int count;
}
