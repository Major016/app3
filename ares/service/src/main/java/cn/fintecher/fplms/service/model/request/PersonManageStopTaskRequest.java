package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import java.util.List;

@Data
public class PersonManageStopTaskRequest {
    private List<Long> taskIds;
}
