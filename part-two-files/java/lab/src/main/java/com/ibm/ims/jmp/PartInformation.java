package com.ibm.ims.jmp;

public class PartInformation {
    private String partKey = "";
    private String partName = "";
    private String partDesc = "";
    private String segmentNumber = "";
    private String outputMessage = "";

    public String getPartKey () {
        return this.partKey;
    }

    public void setPartKey (String partKey) {
        this.partKey = partKey;
    }   

    public String getPartName () {
        return this.partName;
    }

    public void setPartName (String partName) {
        this.partName = partName;
    }   

    public String getPartDesc () {
        return this.partDesc;
    }

    public void setPartDesc (String partDesc) {
        this.partDesc = partDesc;
    }   

    public String getSegmentNumber () {
        return this.segmentNumber;
    }

    public void setSegmentNumber (String segmentNumber) {
        this.segmentNumber = segmentNumber;
    }   

    public String getOutputMessage () {
        return this.outputMessage;
    }

    public void setOutputMessage (String outputMessage) {
        this.outputMessage = outputMessage;
    }   

}
