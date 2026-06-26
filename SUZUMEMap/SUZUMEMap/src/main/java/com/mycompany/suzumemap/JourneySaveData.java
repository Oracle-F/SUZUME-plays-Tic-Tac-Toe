/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package com.mycompany.suzumemap;

/**
 *
 * @author Administrator
 */
import java.io.Serializable;
import java.util.List;

public class JourneySaveData implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public String saveName;
    public String saveTime;
    public int currentRow;
    public int currentCol;
    public List<int[]> walkedPath;
    public int completedStations;
    public int totalStations;
    public boolean isJourneyActive;
    
    public JourneySaveData(String saveName, String saveTime, 
                          int currentRow, int currentCol,
                          List<int[]> walkedPath,
                          int completedStations, int totalStations,
                          boolean isJourneyActive) {
        this.saveName = saveName;
        this.saveTime = saveTime;
        this.currentRow = currentRow;
        this.currentCol = currentCol;
        this.walkedPath = walkedPath;
        this.completedStations = completedStations;
        this.totalStations = totalStations;
        this.isJourneyActive = isJourneyActive;
    }
}