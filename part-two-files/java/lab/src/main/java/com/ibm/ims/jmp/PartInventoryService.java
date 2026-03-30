package com.ibm.ims.jmp;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp; 

public class PartInventoryService {
    private Connection imsConnection;
    private Statement statement;
    private ResultSet resultSet;
    private String outputMessage;
    private String sql;
    private String tableName;

    public PartInventoryService(Connection imsConnection) {
        this.imsConnection = imsConnection;
        this.sql = "";
        this.outputMessage = "";
        this.tableName = "DBPCB01.PARTROOT";

    }

    public String addPart(PartInformation part) throws SQLException {
        int insertCount = 0;
        this.statement = this.imsConnection.createStatement();
        this.sql = "INSERT INTO " + this.tableName + " (PARTKEY, PARTNAME, PARTDESC) VALUES ('" + part.getPartKey()
                + "', '" + part.getPartName() + "', '" + part.getPartDesc() + "')"; 

        insertCount = this.statement.executeUpdate(this.sql);
        writeSQLToJobLog(this.sql);

        if(insertCount > 0) {
            this.outputMessage = "INFO: PART WITH PARTKEY " + part.getPartKey() +
             " WAS SUCCESSFULLY ADDED, COUNT = " + insertCount;
        } else {
            this.outputMessage = "ERROR: PART WITH PARTKEY " + part.getPartKey() +
             " WAS NOT ADDED SUCCESSFULLY";
        }

        writeToJobLog(outputMessage);
        this.statement.close();
        return this.outputMessage;
    }

    public String deletePart(String partKey) throws SQLException{
        int deleteCount = 0;
        this.statement = this.imsConnection.createStatement();
        this.sql = "DELETE FROM " + this.tableName + " WHERE PARTKEY = '" + partKey + "'";
        deleteCount = this.statement.executeUpdate(this.sql);
        writeSQLToJobLog(this.sql);
        
        if(deleteCount > 0 ) {
            this.outputMessage = "INFO PART WITH PARTKEY " + partKey + " WAS SUCCESSFULLY DELETED, COUNT = " + deleteCount; 
        }
        else {
            this.outputMessage = "ERROR: PART WITH PARTKEY " + partKey + " WAS NOT DELETED SUCCESSFULLY";
        }
        
        writeToJobLog(this.outputMessage);
        this.statement.close();
        return this.outputMessage;
    }

    public String updatePart(PartInformation part) throws SQLException {
        int updateCount = 0;
        this.statement = this.imsConnection.createStatement();
        this.sql = "UPDATE " + this.tableName + " SET PARTNAME = '" + part.getPartName() + 
                   "', PARTDESC = '" + part.getPartDesc() + "' WHERE PARTKEY = '" + part.getPartKey() + "'";
        
        updateCount = this.statement.executeUpdate(this.sql);
        writeSQLToJobLog(this.sql);

        if (updateCount > 0) {
            this.outputMessage = "INFO: PART WITH PARTKEY " + part.getPartKey() +
             " WAS SUCCESSFULLY UPDATED, COUNT = " + updateCount;
        } else {
            this.outputMessage = "ERROR: PART WITH PARTKEY " + part.getPartKey() +
             " WAS NOT UPDATED SUCCESSFULLY";   
        }

        writeToJobLog(this.outputMessage);
        this.statement.close();
        return this.outputMessage;
    }

    public String getContact(String partKey) throws SQLException {
        int rowCount = 0;
        this.statement = this.imsConnection.createStatement();
        this.sql = "SELECT * FROM " + this.tableName + " WHERE PARTKEY = '" + partKey + "'";
       
        this.resultSet = this.statement.executeQuery(this.sql);
        writeSQLToJobLog(this.sql);

        while(this.resultSet.next()){
            rowCount++;
            this.outputMessage = "PARTKEY: " + this.resultSet.getString("PARTKEY") +
                                 ", PARTNAME: " + this.resultSet.getString("PARTNAME") +
                                 ", PARTDESC: " + this.resultSet.getString("PARTDESC");
        
        }

        if (rowCount == 0) {
            this.outputMessage = "ERROR: NO PART WITH PARTKEY " + partKey + " WAS FOUND"; 
        }

        writeToJobLog(this.outputMessage);
        this.resultSet.close();
        this.statement.close();
        return this.outputMessage;
    }

    private static void writeToJobLog(String text) {
		Timestamp ts = new Timestamp(System.currentTimeMillis());
		System.out.println(" " + ts + " " + text);
	}

	private static void writeSQLToJobLog(String text) {
        Timestamp ts = new Timestamp(System.currentTimeMillis());
        System.out.println(" " + ts + " SQL: " + text);
    }
}
