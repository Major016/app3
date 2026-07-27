package cn.fintecher.fplms.service.model.response;

import lombok.Data;

import java.io.Serializable;

/**
 * CollectionCore响应结果
 *
 * @author shijianpeng
 */
@Data
public class CollectionCoreResultResponse<T> implements Serializable {
    private static final long serialVersionUID = -6094383480455981827L;
    private Integer code;
    private String message;
    private T data;
}
