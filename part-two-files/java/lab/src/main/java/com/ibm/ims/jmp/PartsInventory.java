package com.ibm.ims.jmp;

import com.ibm.ims.dli.DLIException;
import com.ibm.ims.dli.tm.Application;
import com.ibm.ims.dli.tm.ApplicationFactory;
import com.ibm.ims.dli.tm.IOMessage;
import com.ibm.ims.dli.tm.MessageQueue;
import com.ibm.ims.dli.tm.Transaction;
import com.ibm.ims.jdbc.IMSDataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;

public class PartsInventory {

    
    private static boolean getNewConnection = false;
    public static int callCount = 0;
    private static Connection imsConnection = null;

    public static void main(String[] args) {

        ++callCount;
		writeToJoblog("Parts Inventory (Version 3.0 CATLG) application called, count = " + callCount);
		Application app = ApplicationFactory.createApplication();
		Transaction tran = app.getTransaction();
		MessageQueue messageQueue = app.getMessageQueue();
        IOMessage inputMessage = null;
		IOMessage outputMessage = null;
		String errorMessage = "";
		Boolean foundError = false;
        String action = "";
        String partKey = "";
        String partName = "";
        String partDesc = "";

        // Potential Additions
        // ---ADD IN System time between start and end of processing for perf monitoring

        if(imsConnection== null || getNewConnection){
            getNewConnection = false;
            
            try {
                if (getNewConnection) {
                    imsConnection.close();
                    writeToJoblog("Getting new database connection");
                }

                IMSDataSource ds = new IMSDataSource();
                ds.setDriverType(2); 
                ds.setDatabaseName("xml://JMPPARTS");
                ds.setUser("MYUSER");
                ds.setPassword("MYPASS");
                imsConnection = ds.getConnection();

            }   catch (SQLException sqle) {
                
                writeToJoblog("1:SQLException encountered");
				writeToJoblog(sqle.getMessage());
				imsConnection = null;
				foundError = true;
				if (sqle.getMessage().length() > 500) {
					errorMessage = sqle.getMessage().substring(0, 500);
				} else {
					errorMessage = sqle.getMessage();
				}
            }


    }

    try {
        inputMessage = app.getIOMessage("class://com.ibm.ims.jmp.message.PartInfoInput");
        outputMessage = app.getIOMessage("class://com.ibm.ims.jmp.message.PartInfoOutput");
        if (!foundError) {
            while (messageQueue.getUnique(inputMessage)) {
                action = inputMessage.getString("IN_COMMAND").trim();
                partKey = inputMessage.getString("PARTKEY").trim();

                if (action.equalsIgnoreCase("ADD") || action.equalsIgnoreCase("UPD")) {
                    partName = inputMessage.getString("PARTNAME").trim();
                    partDesc = inputMessage.getString("PARTDESC").trim();
                }

                PartInformation part = new PartInformation();
                part.setPartKey(partKey);
                part.setPartName(partName);
                part.setPartDesc(partDesc);
                PartInventoryService partService = new PartInventoryService(imsConnection);

                if (partService != null) {
                    String returnMessage = "";
                    if (action.equalsIgnoreCase("ADD")) {
                        returnMessage = partService.addPart(part);
                    }
                    else if (action.equalsIgnoreCase("DEL")) {
                        returnMessage = partService.deletePart(part.getPartKey());
                    }
                    else if (action.equalsIgnoreCase("UPD")) {
                        returnMessage = partService.updatePart(part);
                    }
                    else if (action.equalsIgnoreCase("GET")) {
                        returnMessage = partService.getContact(part.getPartKey());
                    }
                    else {
                        returnMessage = "ERROR: INVALID COMMAND WAS SPECIFIED";
                    
                    }
                        outputMessage.setString("RETURN_MSG", returnMessage);
                        messageQueue.insert(outputMessage, MessageQueue.DEFAULT_DESTINATION);
                        tran.commit();
                    
                }
            }
        }    
        else {
				// Return error encountered when setting up the Connection
				// to the IMS Database
				try {
					
					outputMessage.setString("ERROR_MSG", errorMessage);
					messageQueue.insert(outputMessage, MessageQueue.DEFAULT_DESTINATION);
					
				} catch (DLIException e1) {
					writeToJoblog("2:DLIException encountered");
					writeToJoblog(e1.getMessage());					
				}
			}	
		} catch (SQLException e) {			

			writeToJoblog("3:SQLException encountered");
			writeToJoblog(e.getMessage());			
			
			try {

				if (e.getMessage().length() > 500) {
					outputMessage.setString("ERROR_MSG", e.getMessage().substring(0, 500));
				} else {
					outputMessage.setString("ERROR_MSG", e.getMessage());
				}
					
				messageQueue.insert(outputMessage, MessageQueue.DEFAULT_DESTINATION);

			} catch (DLIException e1) {
				writeToJoblog("4:DLIException encountered");
				writeToJoblog(e1.getMessage());
			}			
		
		} catch (Exception e) {

			writeToJoblog("5:Exception encountered");
			writeToJoblog(e.getMessage());

			try {

				if (e.getMessage().length() > 500) {
					outputMessage.setString("ERROR_MSG", e.getMessage().substring(0, 500));
				} else {
					outputMessage.setString("ERROR_MSG", e.getMessage());
				}
					messageQueue.insert(outputMessage, MessageQueue.DEFAULT_DESTINATION);

			} catch (DLIException e1) {
				writeToJoblog("6:DLIException encountered");
				writeToJoblog(e1.getMessage());
			}

		} finally {

			app.end();
		}
	
	

	
		

    }
    private static void writeToJoblog(String text) {
		
		
		Timestamp ts = new Timestamp(System.currentTimeMillis());
		System.out.println(" " + ts + " " + text);
	}

}
