package cn.caijiajia.textengine.acl.resp.collectioncallservice;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 贷后模型服务通用接口响应类
 * @param <T> T
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CollectionCallBaseResp<T> {

    /**
     * 请求是否成功
     */
    private Boolean success;
    /**
     * 响应数据
     */
    private T data;

}
