package cn.caijiajia.aresplus.dto.req;

import lombok.Data;

import java.util.List;

@Data
public class OutSourceBatchRecordFileRequest {

    private List<OutSourceBatchRecordRequest> data;

}