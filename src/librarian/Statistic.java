package librarian;

/**
 *
 * @author Djkcool
 * One Lib
 */

public class Statistic {
    // Variables
    private int statisticID, intData;
    private String stringData;
    
    public Statistic(int ID, int iData, String sData) {
        this.statisticID = ID;
        this.intData = iData;
        this.stringData = sData;
    }

    // Getters
    public int getStatisticID() {
        return statisticID;
    }

    public int getIntData() {
        return intData;
    }

    public String getStringData() {
        return stringData;
    }

    // Setters
    public void setStatisticID(int statisticID) {
        this.statisticID = statisticID;
    }

    public void setIntData(int intData) {
        this.intData = intData;
    }

    public void setStringData(String stringData) {
        this.stringData = stringData;
    }

    @Override
    public String toString() {
        return "Statistic:\nstatisticID= " + statisticID + "\nintData= " 
                + intData + "\nstringData= " + stringData;
    }
    
    
}
