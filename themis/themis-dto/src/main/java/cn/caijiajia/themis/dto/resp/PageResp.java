package cn.caijiajia.themis.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * PageResp
 *
 * @param <T> the type parameter
 * @author shijianpeng
 * @see com.github.pagehelper.Page
 */
@Data
public class PageResp<T> implements Serializable {
    private static final long serialVersionUID = -5314937209039580523L;
    @ApiModelProperty("总元素")
    private Long total;
    @ApiModelProperty("总页数")
    private Integer pages;
    @ApiModelProperty("list")
    private List<T> list;

    /**
     * 分页数据
     *
     * @param <T>   the type parameter
     * @param total total
     * @param pages pages
     * @param list  list
     * @return <T>
     */
    public static <T> PageResp<T> of(Long total, Integer pages, List<T> list) {
        if (list == null || list.isEmpty()) {
            return empty();
        }
        PageResp<T> pageResp = new PageResp<>();
        pageResp.setTotal(total);
        pageResp.setPages(pages);
        pageResp.setList(list);
        return pageResp;
    }

    /**
     * empty
     *
     * @param <T> T
     * @return PageResp<T> page resp
     */
    public static <T> PageResp<T> empty() {
        PageResp<T> pageResp = new PageResp<>();
        pageResp.setTotal(0L);
        pageResp.setPages(0);
        pageResp.setList(Collections.emptyList());
        return pageResp;
    }
}
