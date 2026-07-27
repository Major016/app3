package cn.fintecher.fplms.service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 字典
 *
 * @author shijianpeng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DictDTO implements Serializable {
    private static final long serialVersionUID = -9063909643762727384L;
    private String code;
    private String name;
}
