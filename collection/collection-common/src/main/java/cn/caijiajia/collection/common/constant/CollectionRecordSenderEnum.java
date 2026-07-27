package cn.caijiajia.collection.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

/**
 * <p>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
@Getter
@AllArgsConstructor
public enum CollectionRecordSenderEnum {

    SYSTEM(1,"SYSTEM"),
    CUSTOMER(2,"CUSTOMER");

    private Integer code;
    private String label;

    public static String getLabelByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (CollectionRecordSenderEnum each : CollectionRecordSenderEnum.values()) {
            if (each.code.equals(code)) {
                return each.getLabel();
            }
        }
        return null;
    }

}
