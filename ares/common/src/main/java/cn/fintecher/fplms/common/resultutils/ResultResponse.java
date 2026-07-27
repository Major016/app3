package cn.fintecher.fplms.common.resultutils;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ydeng
 * @version 1.0
 * @date 2021/9/23 18:02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResultResponse<T> {
    private Integer code;

    private String message;

    private T data;
}
