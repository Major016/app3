package cn.caijiajia.aresplus.dto.resp.personmgm;

import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class TaskDetailResponse {

    private Long id;

    private Long taskId;

    private String taskExecutionName;

    private String ruleConfigType;

    private String itemCode;

    private String itemName;

    private String itemGroup;

    private Integer priority;

    private Date executeTime;

    private String status;

    private String errorMessage;

    private Date createdAt;

    private Date updatedAt;

    private JSONObject executeValue;

    private List<PersonSchedulingExcelModel> excelModel;

    /**
     * 调整类型
     */
    private String adjustmentMode;
}
