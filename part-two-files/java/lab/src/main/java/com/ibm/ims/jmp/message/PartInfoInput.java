package com.ibm.ims.jmp.message;

import com.ibm.ims.application.IMSFieldMessage;
import com.ibm.ims.base.DLITypeInfo;

public class PartInfoInput extends IMSFieldMessage {
    static DLITypeInfo[] fieldInfo = new DLITypeInfo[]{new DLITypeInfo("IN_COMMAND", 3, 1, 4), new DLITypeInfo("PARTKEY", 3, 5, 17),
    new DLITypeInfo("PARTNAME", 3, 22, 12), new DLITypeInfo("PARTDESC", 3, 26, 21)
};
    // IMSFieldMessage(DLITypeInfo[] typeInfo, int length, boolean isSPA)
    public PartInfoInput() {
        super(fieldInfo, 46, false);
    }
}
