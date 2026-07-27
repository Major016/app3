package cn.caijiajia.collectioncore.common.resp.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/13
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SubDepartmentResponse {

    private Long id;

    private String deptName;

    private String deptCode;

    private String deptNo;

    private String description;

    private String deptField;

    private String companyCode;

    private Long parentId;

    private String parentCode;

    private String deptOwnerUserName;
}
