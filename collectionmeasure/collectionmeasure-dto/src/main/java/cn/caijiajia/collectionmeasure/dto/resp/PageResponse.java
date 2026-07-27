package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Page
 *
 * @author shijianpeng
 * @see com.github.pagehelper.Page
 */
@Data
public class PageResponse<T> implements Serializable {
    private static final long serialVersionUID = -5314937209039580523L;
    @ApiModelProperty("总元素")
    private Long total;
    @ApiModelProperty("总页数")
    private Integer pages;
    @ApiModelProperty("list")
    private List<T> list;
    @ApiModelProperty("额外字段")
    private Object extraField;

    /**
     * 分页数据
     *
     * @param total total
     * @param pages pages
     * @param list  list
     * @return <T>
     */
    public static <T> PageResponse<T> of(Long total, Integer pages, List<T> list) {
        if (list == null || list.isEmpty()) {
            return empty();
        }
        PageResponse<T> pageResponse = new PageResponse<>();
        pageResponse.setTotal(total);
        pageResponse.setPages(pages);
        pageResponse.setList(list);
        return pageResponse;
    }

    /**
     * 分页数据
     * @param total total
     * @param list  list
     * @return <T>
     */
    public static <T> PageResponse<T> of(Long total,List<T> list) {
        if (list == null || list.isEmpty()) {
            return empty();
        }
        PageResponse<T> pageResponse = new PageResponse<>();
        pageResponse.setTotal(total);
        pageResponse.setList(list);
        return pageResponse;
    }

    /**
     * empty
     *
     * @param <T> T
     * @return PageResponse<T>
     */
    public static <T> PageResponse<T> empty() {
        PageResponse<T> pageResponse = new PageResponse<>();
        pageResponse.setTotal(0L);
        pageResponse.setPages(0);
        pageResponse.setList(Collections.emptyList());
        return pageResponse;
    }

    /**
     * 分页数据
     * @param total total
     * @param pages pages
     * @param list  list
     * @param extraField extraField
     * @return <T>
     * @param <T> <T>
     */
    public static <T> PageResponse<T> of(Long total, Integer pages, List<T> list, Object extraField) {
        if (list == null || list.isEmpty()) {
            PageResponse<T> pageResponse = new PageResponse<>();
            pageResponse.setTotal(0L);
            pageResponse.setPages(0);
            pageResponse.setList(Collections.emptyList());
            pageResponse.setExtraField(extraField);
            return pageResponse;
        }
        PageResponse<T> pageResponse = new PageResponse<>();
        pageResponse.setTotal(total);
        pageResponse.setPages(pages);
        pageResponse.setList(list);
        pageResponse.setExtraField(extraField);
        return pageResponse;
    }
}
