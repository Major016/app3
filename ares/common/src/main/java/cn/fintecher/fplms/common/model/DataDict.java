package cn.fintecher.fplms.common.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 *  @author
 * Created by ChenChang on 2018/6/12.
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class DataDict {
    private String code;
    private String name;

    public DataDict(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
