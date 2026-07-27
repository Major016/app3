package cn.caijiajia.collection.form.req;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author xun.wang
 * @description PageReq
 * @date 2020/9/9 11:40 上午
 */
@Data
@NoArgsConstructor
public class PageReq implements Serializable {
    private int pageNum=1;
    private int pageSize=10;
}
