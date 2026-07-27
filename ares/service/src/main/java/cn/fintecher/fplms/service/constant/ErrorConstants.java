package cn.fintecher.fplms.service.constant;

import lombok.Data;

@Data
public class ErrorConstants {

    public static final Integer WORKER_ORDER_TRANSFER_ERROR_CODE = 10000;
    public static final String WORKER_ORDER_TRANSFER_ERROR_MSG = "已完成, 已踢退和已过期状态不可进行转派操作";


}
