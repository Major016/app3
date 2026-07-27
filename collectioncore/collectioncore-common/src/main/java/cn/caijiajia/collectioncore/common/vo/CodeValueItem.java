package cn.caijiajia.collectioncore.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * code与value
 * @author andone1024
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CodeValueItem {

    private String code;

    private String name;

}
