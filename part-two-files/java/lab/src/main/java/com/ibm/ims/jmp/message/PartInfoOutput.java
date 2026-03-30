package com.ibm.ims.jmp.message;

import com.ibm.ims.application.IMSFieldMessage;
import com.ibm.ims.base.DLITypeInfo;

public class PartInfoOutput extends IMSFieldMessage {
   // does serial version UID need to be included 
   static DLITypeInfo[] fieldInfo = new DLITypeInfo[]{new DLITypeInfo("RETURN_MSG", 3, 1, 200),
   new DLITypeInfo("ERROR_MSG", 3, 201, 500)
};

   public PartInfoOutput() {
        super(fieldInfo, 700, false);
   }
}
   
