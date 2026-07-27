package cn.caijiajia.aresplus.application.service.outsource;

import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseInfoMapper;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
public class OutsourceSyncService {
    private static final Logger logger = LoggerFactory.getLogger(OutsourceSyncService.class);

    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;

    //外包数据同步消息主题
    private static final String DATA_SYNC_TOPIC = "outsource_sync";

    //外包数据删除消息主题
    private static final String DATA_DELETE_TOPIC = "outsource_delete";

    //外包同步催记信息消息主题
    private static final String RECORD_SYNC_TOPIC = "record_to_outsource";

    //外包同步联系人信息主题
    private static final String CONTACT_SYNC_TOPIC = "contact_to_outsource";

    //外包同步地址信息主题
    private static final String ADDRESS_SYNC_TOPIC = "address_to_outsource";

    //催记平台案件批注
    private static final String REMARK_SYNC_TOPIC = "case_remark_to_outsource";

    //批量外包同步联系人信息主题
    private static final String BATCH_CONTACT_SYNC_TOPIC = "batch_contact_sync_outsource";

    //批量外包同步地址信息主题
    private static final String BATCH_ADDRESS_SYNC_TOPIC = "batch_address_sync_outsource";

    //外包同步代码参数消息主题
    private static final String CODE_CONFIG_SYNC_TOPIC = "code_config_sync_topic";

    //外包同步外包公司消息主题
    private static final String ORG_OUT_COMPONY_SYNC_TOPIC = "org_out_compony_sync_topic";
    //催记平台案件批注
    private static final String SMS_TEMPLATE_SYNC_TOPIC = "sms_template_to_outsource";

    //向外包系统更新部分历史案件信息
    private static final String DO_HISTORY_CASE_UPDATE_TO_OUT_TOPIC = "do_history_case_update_to_out";

    //外包信息记录同步主题
    private static final String SMS_RECORD_SYNC_TOPIC = "sms_record_to_outsource";

    private static final String DO_CASE_UPDATE_TO_OUT_TOPIC = "do_case_update_to_out";

    //同步标签到外包平台主题
    private static final String USER_TAG_TO_OUT = "user_tag_to_out";
    //同步案件调整类型到外包平台主题
    private static final String CASE_ADJUST_TYPE_TO_OUT = "case_adjust_type_to_out";
    //同步剔除案件池到外包平台主题
    private static final String ELIMINATE_RECORD_TO_OUT_SOURCE = "eliminate_record_to_out_source";
    //同步客户/账户标签调整
    private static final String CUST_AND_ACCOUNT_TAG_TO_OUT = "cust_and_account_tag_to_out";

}
