package cn.caijiajia.collectionengine.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 查询工作手机列表分页
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkPhoneQueryReq {

    /**
     * 每页条数
     */
    private Integer pageSize;

    /**
     * 当前页
     */
    private Integer currentPage;

    /**
     * 关键字
     */
    private String keyWords;
}
