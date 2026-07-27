package cn.caijiajia.textengine.common.resp.api;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 开场白返回信息
 *
 * @author yaosongbing
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "GreetingResp", description = "开场白返回信息")
public class GreetingResp {

    /**
     * 开场白
     */
    private String content;

}
