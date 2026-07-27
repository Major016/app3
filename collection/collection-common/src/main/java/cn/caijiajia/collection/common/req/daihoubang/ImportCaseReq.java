package cn.caijiajia.collection.common.req.daihoubang;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportCaseReq {

    /**
     * 任务Id
     */
    @NotBlank(message = "taskId不能为空")
    private String taskId;

    /**
     * 贷后邦案件
     */
    private List<DhbCase> dhbCases;

}
