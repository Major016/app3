package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import java.util.List;

/**
 * @author wdy
 * @date 2022-09-14
 */
@Data
public class QueryValueListReq {

    private String uid;

    private List<String> keys;
}
