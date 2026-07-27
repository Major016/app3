package cn.fintecher.fplms.service.model.response;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * Page
 *
 * @author shijianpeng
 */
@Data
public class PageDataResponse<T> implements Serializable {
    private static final long serialVersionUID = -5314937209039580523L;
    private List<T> content;
    private Long totalElements;
    private Integer totalPages;
}
