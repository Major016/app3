package cn.fintecher.fplms.service.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FieldsResponse {

    private Long id;

    private String fieldCode;

    private String fieldName;

    private String fieldValue;

    private Integer isParent;

    private String parentCode;

}
