package cn.caijiajia.aresplus.dto.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * Page
 *
 * @author shijianpeng
 */
@Data
public class PageResponse<T> implements Serializable {
    private static final long serialVersionUID = -5314937209039580523L;
    @ApiModelProperty("内容")
    private List<T> content;
    @ApiModelProperty("总元素")
    private Long totalElements;
    @ApiModelProperty("总页数")
    private Integer totalPages;

    /**
     * 分页数据
     *
     * @param content       content
     * @param totalElements totalElements
     * @param pageSize      pageSize
     * @return <T>
     */
    public static <T> PageResponse<T> ofPageSize(List<T> content, Long totalElements, Integer pageSize) {
        PageResponse<T> pageResponse = new PageResponse<>();
        pageResponse.setContent(content);
        pageResponse.setTotalElements(totalElements);
        pageResponse.setTotalPages((int) ((totalElements / pageSize) + (totalElements % pageSize > 0 ? 1 : 0)));
        return pageResponse;
    }

    /**
     * 分页数据
     *
     * @param totalElements totalElements
     * @param pageSize      pageSize
     * @return <T>
     */
    public static <T> PageResponse<T> ofPageSize(Long totalElements, Integer pageSize) {
        PageResponse<T> pageResponse = new PageResponse<>();
        pageResponse.setTotalElements(totalElements);
        pageResponse.setTotalPages((int) ((totalElements / pageSize) + (totalElements % pageSize > 0 ? 1 : 0)));
        return pageResponse;
    }

    /**
     * 分页数据
     *
     * @param content       content
     * @param totalElements totalElements
     * @param totalPages    totalPages
     * @return <T>
     */
    public static <T> PageResponse<T> of(List<T> content, Long totalElements, Integer totalPages) {
        PageResponse<T> pageResponse = new PageResponse<>();
        pageResponse.setContent(content);
        pageResponse.setTotalElements(totalElements);
        pageResponse.setTotalPages(totalPages);
        return pageResponse;
    }

    /**
     * 分页数据
     *
     * @param totalElements totalElements
     * @param totalPages    totalPages
     * @return <T>
     */
    public static <T> PageResponse<T> of(Long totalElements, Integer totalPages) {
        PageResponse<T> pageResponse = new PageResponse<>();
        pageResponse.setTotalElements(totalElements);
        pageResponse.setTotalPages(totalPages);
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
        pageResponse.setContent(Collections.emptyList());
        pageResponse.setTotalElements(0L);
        pageResponse.setTotalPages(0);
        return pageResponse;
    }
}
