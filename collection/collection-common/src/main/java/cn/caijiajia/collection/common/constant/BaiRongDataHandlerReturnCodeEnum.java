package cn.caijiajia.collection.common.constant;

import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.Map;

/**
 * BaiRongDataHandlerReturnCodeEnum
 *
 * @Description : 百融数据处理通用接口响应码枚举
 * @Author : XianFu Zhao
 * @Date : 2021/6/24 4:56 下午
 * @Version : 1.0.0
 */
public enum BaiRongDataHandlerReturnCodeEnum {

    /**
     * SUCCESS
     */
    SUCCESS("000000", "成功", "无"),
    ERROR1("50001", "method参数未匹配到指定操作", "检查method参数是否正确"),
    ERROR2("50002", "上传jsonData格式错误", "检查jsonData参数格式是否正确"),
    ERROR3("50003", "公司id不能为空", "检查后台管理系统apiCode配置是否正确"),
    ERROR4("50004", "未获取到公司相关信息", "检查后台apiCode配置是否正确"),
    ERROR5("50005", "数据内容验证到错误", "查看接口返回的message做相应修改"),
    ERROR6("50006", "特殊名单类型为空或参数不正确", "检查是否传递了blackOrWhite字段"),
    ERROR7("50007", "参数缺少上传模板编号", "参数缺少上传模板编号"),
    ERROR8("50008", "上传通用模板编号错误，未获取到相关模板信息", "检查传递的modelNumber系统内是否存在，类型是否正确"),
    ERROR9("50009", "案源机构id不能为空", "检查是否传递了sourceCompanyId字段"),
    ERROR10("50010", "案源机构不存在", "检查sourceCompanyId是否正确"),
    ERROR11("50011", "参数缺少专案名称", "检查是否传递了specialCaseName字段"),
    ERROR12("50012", "参数缺少上传策略编号或上传至案件池", "检查是否传递了strategyNumber或uploadTo字段"),
    ERROR13("50013", "上传至智能案件池需指定策略编号", "检查是否传递了strategyNumber字段"),
    ERROR14("50014", "上传至案件池参数错误", "检查uploadTo字段是否正确"),
    ERROR15("50015", "上传策略编号错误，未获取到相关策略信息或模板已删除", "检查strategyNumber字段是否正确，对应模板是否未删除"),
    ERROR16("50016", "获取话术列表失败", "稍后重试，如多次异常请联系管理员"),
    ERROR17("50017", "上传数据数量超限", "JsonData内数量超限(默认2k条)"),
    ERROR18("50018", "缺少info参数", "检查info字段是否正确"),
    ERROR19("50019", "参数上传序列号为空", "检查序列号是否存在"),
    ERROR20("50020", "该序列号查询结果为空", "检查序列号是否存在"),
    ERROR21("50021", "专案名称超过长度限制", "专案名称超过长度限制"),
    ERROR22("900025", "拨打结果不存在", "请稍后重试"),
    ERROR23("900026", "发送结果不存在", "请稍后重试"),
    ERROR24("900027", "案件不存在", "检查参数是否正确"),

    ;

    private static final Map<String, BaiRongDataHandlerReturnCodeEnum> STRING_MAP = Maps.newHashMapWithExpectedSize(8);

    static {
        Arrays.stream(values()).forEach(item -> STRING_MAP.put(item.code, item));
    }

    private final String code;
    private final String desc;
    private final String handlerDesc;

    BaiRongDataHandlerReturnCodeEnum(String code, String desc, String handlerDesc) {
        this.code = code;
        this.desc = desc;
        this.handlerDesc = handlerDesc;
    }

    public String getCode() {
        return this.code;
    }

    public String getDesc() {
        return this.desc;
    }

    public String getHandlerDesc() {
        return this.handlerDesc;
    }

    public static BaiRongDataHandlerReturnCodeEnum getEnumByCode(String code) {
        return STRING_MAP.getOrDefault(code, null);
    }

}
