package cn.fintecher.fplms.service.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ydeng
 * @version 1.0
 * @date 2021/9/24 13:25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse {
    long total;
    Object data;
}
