package cn.caijiajia.collectionchannel.infrastructure.configuration;

import cn.caijiajia.collectionchannel.infrastructure.dto.BpoUploadConfig;
import cn.caijiajia.collectionchannel.infrastructure.dto.HttpClientApiConfigDTO;
import cn.caijiajia.collectionchannel.infrastructure.dto.LostContactRepairConfig;
import cn.caijiajia.collectionchannel.infrastructure.dto.OrderTagTypeFilterConfig;
import cn.caijiajia.collectionchannel.infrastructure.dto.TenantConfig;
import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import com.google.common.collect.Maps;
import lombok.Getter;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The type Configs.
 */
@AppConf
@Getter
public class Configs {
    @ConfElement(name = "test_int")
    private Integer testInt;
    /**
     * 银行卡渠道枚举配置
     */
    @ConfElement(name = "collection_channel_card_function_config")
    private Map<String, String> cardFunctionConfig;

    @ConfElement(name = "collection_channel_followup_split_num")
    private Integer collectionChannelFollowupSplitNum =100;

    @ConfElement(name = "collection_channel_followup_password")
    private String collectionChannelFollowupPassword ="123456";

    @ConfElement(name = "collection_channel_followup_account")
    private Map<String, FollowupAccount> collectionChannelFollowupAccount;

    /**
     *贷后催收特殊资方订单过滤配置
     */
    @ConfElement(name = "collection_special_fund_order_filter")
    private Map<String, String> collectionSpecialFundOrderFilter = Maps.newHashMap();
    /**
     * 租户配置
     */
    @ConfElement(name = "collection_channel_tenant_config")
    private Map<String, TenantConfig> collectionChannelTenantConfig = Maps.newHashMap();
    /**
     * BPO离线数据上传解析与入库窗口期
     */
    @ConfElement(name = "collection_channel_bpo_upload_config")
    private BpoUploadConfig bpoUploadConfig;
    /**
     * BPO离线数据Excel字段映射
     */
    @ConfElement(name = "collection_channel_bpo_excel_mapping_config")
    private Map<String, Map<String, Map<String, String>>> bpoExcelMappingConfig;
    /**
     * 数据库批量保存每次最大数量
     */
    @ConfElement(name = "collection_channel_sql_batch_save_max_size")
    private Integer sqlBatchSaveMaxSize = 500;
    /**
     * bpoExcel:maxUseMapCacheSize
     */
    @ConfElement(name = "collection_channel_sql_batch_save_max_size")
    private Integer bpoExcelMaxUseMapCacheSize = 5;
    /**
     * bpoExcel:maxCacheActivateSize
     */
    @ConfElement(name = "collection_channel_sql_batch_save_max_size")
    private Integer bpoExcelMaxCacheActivateSize = 20;
    /**
     * HttpClient Api调用配置
     */
    @ConfElement(name = "collection_channel_http_client_api_config")
    private Map<String, HttpClientApiConfigDTO> httpClientApiConfigMap;

    /**
     * 施压点排序配置
     */
    @ConfElement(name = "collection_channel_pressing_key_sort_config")
    private List<String> pressingKeySortList= Stream.of("人工电话","AI","短信","微信").collect(Collectors.toList());
    /**
     * FundsPartner
     */
    @ConfElement(name = "FundsPartner")
    private Map<String, FundsPartner> fundsPartner;

    /**
     *  过程标、处置标
     */
    @ConfElement(name = "aresplus_order_tag_type_filter")
    private OrderTagTypeFilterConfig tagTypeConfig = new OrderTagTypeFilterConfig();

    /**
     * 扣款渠道
     */
    @ConfElement(name = "ares_repayChannel")
    private Map<String, String> repayChannel;

    /**
     * 失联修复HTTP URL映射配置
     * collection_channel_lost_contact_http_url_mapping
     * 支持的逻辑key:
     * - pinan:post:acquire_virtual_no:address - 平安金服获取中间号接口
     */
    @ConfElement(name = "collection_channel_lost_contact_http_url_mapping")
    private Map<String, String> lostContactHttpUrlMapping;

    /**
     * 失联修复配置 - 中间号接口相关配置
     * 配置来自: collection_channel_lost_contact_repair_config
     * 示例:
     * {
     *     "PINAN": {
     *         "userName": "ShuHeSL",
     *         "opCode": "ShuHeSL",
     *         "paKey": "xxxx"
     *     }
     * }
     */
    @ConfElement(name = "collection_channel_lost_contact_repair_config")
    private Map<String, LostContactRepairConfig> lostContactRepairConfig = Maps.newHashMap();

    /**
     * 失联修复加密盐值
     */
    @ConfElement(name = "collection_channel_lost_contact_salt")
    private String lostContactSalt;
}
