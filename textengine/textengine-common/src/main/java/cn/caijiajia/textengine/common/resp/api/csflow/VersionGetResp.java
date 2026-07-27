package cn.caijiajia.textengine.common.resp.api.csflow;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * 获取版本详情响应
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "VersionGetResp", description = "获取版本详情响应")
public class VersionGetResp {

    @ApiModelProperty(value = "版本号")
    private Integer version;

    @ApiModelProperty(value = "版本备注")
    private String remark;

    @ApiModelProperty(value = "版本状态：DRAFT-草稿,DRY_RUN-空跑中,DRY_RUN_DONE-空跑完成,GRAY-灰度中,PUBLISHED-已发布,DEPRECATED-已废弃")
    private String status;

    @ApiModelProperty(value = "流程信息")
    private FlowInfo flowInfo;

    @ApiModelProperty(value = "参数信息")
    private ParamInfo params;

    @ApiModelProperty(value = "画布布局")
    private String canvasLayout;

    @ApiModelProperty(value = "流程YAML原文")
    private String configContent;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "VersionGetResp.FlowInfo", description = "流程信息")
    public static class FlowInfo {

        @ApiModelProperty(value = "流程编码")
        private String flowCode;

        @ApiModelProperty(value = "流程名称")
        private String flowName;

        @ApiModelProperty(value = "描述")
        private String description;

        @ApiModelProperty(value = "流程类型：MAIN-主流程,SUB-子流程")
        private String flowType;

        @ApiModelProperty(value = "流程级别：SMART-智能,EXCLUSIVE-专属")
        private String flowLevel;

        @ApiModelProperty(value = "业务域")
        private String bizDomain;

        @ApiModelProperty(value = "启停状态：INITIALIZED-初始化,ENABLED-启用,DISABLED-停用")
        private String enableStatus;

        @ApiModelProperty(value = "当前生效版本号")
        private Integer effectiveVersion;

        @ApiModelProperty(value = "操作人")
        private String updatedBy;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        @ApiModelProperty(value = "操作时间")
        private Date updatedAt;

        @ApiModelProperty(value = "节点数")
        private Integer nodeCount;

        @ApiModelProperty(value = "连线数")
        private Integer edgeCount;

        @ApiModelProperty(value = "服务数")
        private Integer serviceCount;

        @ApiModelProperty(value = "关联流程列表")
        private List<RelatedFlowResp> relatedFlows;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "VersionGetResp.ParametersInfo", description = "参数信息")
    public static class ParamInfo {

        @ApiModelProperty(value = "随路参数")
        private List<VendorParam> vendorParams;

        @ApiModelProperty(value = "会话变量")
        private List<SlotParam> slotParams;

        @ApiModelProperty(value = "服务变量（API数据）")
        private List<SvcParam> svcParams;

        @ApiModelProperty(value = "变量引用关系")
        private List<ParamReference> paramReferences;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        @ApiModel(value = "ParametersInfo.VendorParam", description = "随路参数定义")
        public static class VendorParam {

            @ApiModelProperty(value = "参数名")
            private String name;

            @ApiModelProperty(value = "参数描述")
            private String desc;

        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        @ApiModel(value = "ParametersInfo.SlotParam", description = "会话变量定义")
        public static class SlotParam {

            @ApiModelProperty(value = "变量名")
            private String name;

            @ApiModelProperty(value = "描述")
            private String desc;

            @ApiModelProperty(value = "来源节点code")
            private String sourceNodeCode;

            @ApiModelProperty(value = "来源节点名称")
            private String sourceNodeName;

            @ApiModelProperty(value = "来源节点类型：START-开始,JUDGEMENT-判断,REPLY-回复,CALL_API-调用服务,FILL_SLOT-信息收集,TRANSFER_TO_HUMAN-转人工,ESCALATE-升级,SUB_FLOW-子流程,RETURN-返回")
            private String sourceNodeType;
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        @ApiModel(value = "ParametersInfo.SvcParam", description = "服务变量定义")
        public static class SvcParam {

            @ApiModelProperty(value = "服务编码")
            private String serviceCode;

            @ApiModelProperty(value = "服务描述")
            private String serviceDesc;

            @ApiModelProperty(value = "来源节点列表（同一 API 可能被多个节点调用）")
            private List<SvcSourceNode> sourceNodes;

            @ApiModelProperty(value = "来源节点code（兼容旧接口，取第一个节点）", notes = "建议使用 sourceNodes")
            private String sourceNodeCode;

            @ApiModelProperty(value = "来源节点名称（兼容旧接口，取第一个节点）", notes = "建议使用 sourceNodes")
            private String sourceNodeName;

            @ApiModelProperty(value = "入参列表")
            private List<ApiParam> input;

            @ApiModelProperty(value = "出参列表")
            private List<ApiParam> output;

            /**
             * 服务调用来源节点。
             */
            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            @ApiModel(value = "SvcParam.SvcSourceNode", description = "服务调用来源节点")
            public static class SvcSourceNode {

                @ApiModelProperty(value = "节点编码")
                private String code;

                @ApiModelProperty(value = "节点名称")
                private String name;

                @ApiModelProperty(value = "节点类型")
                private String type;
            }

            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            @ApiModel(value = "SvcParam.ApiParam", description = "服务参数定义")
            public static class ApiParam {

                @ApiModelProperty(value = "字段名")
                private String name;

                @ApiModelProperty(value = "数据类型")
                private String type;

                @ApiModelProperty(value = "是否必填（入参时有效）")
                private Boolean required;

                @ApiModelProperty(value = "描述")
                private String desc;

                @ApiModelProperty(value = "数组元素结构（仅type=array时）")
                private FieldSchema items;

                @ApiModelProperty(value = "对象字段结构（仅type=object时）")
                private List<FieldDef> properties;

                @Data
                @Builder
                @NoArgsConstructor
                @AllArgsConstructor
                @ApiModel(value = "ApiParam.FieldSchema", description = "数组元素schema")
                public static class FieldSchema {

                    @ApiModelProperty(value = "元素类型")
                    private String type;

                    @ApiModelProperty(value = "元素属性列表")
                    private List<FieldDef> properties;
                }

                @Data
                @Builder
                @NoArgsConstructor
                @AllArgsConstructor
                @ApiModel(value = "ApiParam.FieldDef", description = "字段定义")
                public static class FieldDef {

                    @ApiModelProperty(value = "字段名")
                    private String name;

                    @ApiModelProperty(value = "数据类型")
                    private String type;

                    @ApiModelProperty(value = "描述")
                    private String desc;
                }
            }
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        @ApiModel(value = "ParametersInfo.ParamReference", description = "变量引用关系")
        public static class ParamReference {

            @ApiModelProperty(value = "变量名")
            private String varName;

            @ApiModelProperty(value = "变量类型：VENDOR_PARAM-随路参数,SLOT-会话变量,SVC-服务变量")
            private String varType;

            @ApiModelProperty(value = "读取该变量的节点列表")
            private List<NodeRef> readByNodes;

            @ApiModelProperty(value = "写入该变量的节点列表")
            private List<NodeRef> writtenByNodes;

            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            @ApiModel(value = "ParamReference.NodeRef", description = "节点引用")
            public static class NodeRef {

                @ApiModelProperty(value = "节点code")
                private String nodeCode;

                @ApiModelProperty(value = "节点名称")
                private String nodeName;
            }
        }
    }


}
