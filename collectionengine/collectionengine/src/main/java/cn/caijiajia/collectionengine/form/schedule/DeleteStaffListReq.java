package cn.caijiajia.collectionengine.form.schedule;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class DeleteStaffListReq {
    @NotNull
    private Long queueId;
    private List<Long> staffIdList;
}
