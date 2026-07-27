package cn.caijiajia.collection.bo.outsourcing;

import lombok.*;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * <p>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class KlColRecordReq{

    /**
     * 导入批次号
     */
    @NotBlank
    private String batchNo;

    /**
     * 进件号
     */
    @NotBlank
    private String aCaseId;

    /**
     * 标签
     */
    @NotBlank
    private String label;

    /**
     * 客户催收记录及信息
     */
    @NotBlank
    private List<CollectionRecord> collectionRecordList;


    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CollectionRecord {

        /**
         * 联系人姓名
         */
        @NotBlank
        private String contactName;

        /**
         * 联系人电话
         */
        @NotBlank
        private String contactPhone;

        /**
         * 备注：联系人关系（本人/父母/朋友）
         */
        private String remark;

        /**
         * 催收详情
         */
        @NotBlank
        private List<CollectionDetail> collectionDetailRecordList;

        @Getter
        @Setter
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class CollectionDetail {

            /**
             * 唯一标识（可用来判重）
             */
            @NotBlank
            private Long sessionId;

            /**
             * 类型：1—系统发送；2—用户回复
             */
            @NotBlank
            private Integer type;

            /**
             * 联系人状态
             */
            private String contactStatus;

            /**
             * 发送方式：如果是系统发送，则非空：1-短信；2-语音
             */
            private Integer sendWay;

            /**
             * 发送结果（状态码）
             *
             * 发送类型：用户回复
             * 发送方式：无
             * 发送码：21-接收成功
             *
             * 发送类型：系统发送
             * 发送方式：短信
             * 发送码：10-失败；11-成功；
             *
             * 发送类型：系统发送
             * 发送方式：语音
             * 发送码：1-接听；2-空号；3-关机；4-停号；5-无人接听；6-无法接通；7-通话中；8-其他异常；90-失败；0-撤销（系统主动撤销语音请求）；
             */
            @NotBlank
            private Integer sendResult;

            /**
             * 发送内容
             */
            @NotBlank
            private String content;

            /**
             * 发送时间(毫秒)
             */
            @NotBlank
            private Long time;
        }
    }
}
