package cn.caijiajia.collection.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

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
public enum CollectionTypeEnum {

    MSG(1, "MSG"),
    VOICE(2, "VOICE"),
    AI(3, "AI")
    ;

    private Integer code;
    private String label;

    public static String getLabelByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (CollectionTypeEnum each : CollectionTypeEnum.values()) {
            if (each.code.equals(code)) {
                return each.getLabel();
            }
        }
        return null;
    }
}
