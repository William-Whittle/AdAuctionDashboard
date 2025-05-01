package comp2211_coursework;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import javafx.scene.paint.Color;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CSSUpdater {

  private static final Logger logger = LogManager.getLogger(CSSUpdater.class);

  private static final String filepath = "src/main/resources/Style/Screen.css";


  /**
   *
   */
  public CSSUpdater(){
  }

  /**
   * Updates the colours for different ID's in the css file
   * @param colour1 is the text colour
   * @param colour2 is the screen colour
   * @param colour3 is the button colour
   * @throws Exception for file not existing
   */
  public void updateColours(Color colour1, Color colour2, Color colour3) throws Exception {
    ArrayList<String> lines = new ArrayList<>();
    boolean flag1 = true;
    boolean flag2 = true;
    FileWriter writer;

    BufferedReader reader = new BufferedReader(new FileReader(filepath));

    while (reader.ready()){
      String line = reader.readLine();
      if (line.contains("-fx-text-fill:")){
        line = line.substring(0, line.length() - 8);
        line = line.concat(getHexVal(colour1)).concat(";");
      }
      else {

        if (flag1) {
          if (line.contains(".screen")) {
            flag1 = false;
          }
        }
        if (flag2) {
          if (line.contains(".button")) {
            flag2 = false;
          }
        }
        if (line.contains("-fx-background-color:") && !flag1) {
          line = line.substring(0, line.length() - 8);
          line = line.concat(getHexVal(colour2)).concat(";");
          flag1 = true;
        }
        if (line.contains("-fx-background-color:") && !flag2) {
          line = line.substring(0, line.length() - 8);
          line = line.concat(getHexVal(colour3)).concat(";");
          flag2 = true;
        }
      }
      lines.add(line);
    }
    reader.close();

    //updateFilePath();

    writer = new FileWriter(filepath, false);

    for (String line : lines){
      writer.write(line + "\n");
    }
    writer.close();
  }

  /**
   * Updates the text file parameter in the css file
   * @param size is the new text size
   * @throws Exception for when the file doesn't exist
   */
  public void updateTextSize(int size) throws Exception {
    ArrayList<String> lines = new ArrayList<>();
    boolean flag = true;

    BufferedReader reader = new BufferedReader(new FileReader(filepath));

    while (reader.ready()){
      String line = reader.readLine();
      if (flag) {
        if (line.contains(".label")) {
          flag = false;
        }
      }
      else {
        if (line.contains("-fx-font-size:")) {
          line = line.substring(0, line.length() - 5);
          line = line.concat(String.valueOf(size)).concat("px;");
          flag = true;
        }
      }
      lines.add(line);
    }
    reader.close();

    //updateFilePath();

    FileWriter writer = new FileWriter(filepath, false);

    for (String line : lines){
      writer.write(line + "\n");
    }
    writer.close();
  }

  /**
   * Gets the text size from the css file
   * @return the text size found
   */
  public int getTextSize(){
    try {
      boolean flag = true;
      BufferedReader reader = new BufferedReader(new FileReader(filepath));

      while (reader.ready()) {
        String line = reader.readLine();
        if (flag) {
          if (line.contains(".label")) {
            flag = false;
          }
        } else {
          if (line.contains("-fx-font-size:")) {
            line = line.substring(line.length() - 5, line.length() - 3);
            return Integer.parseInt(line);
          }
        }
      }
      reader.close();
      return -1;
    }
    catch (Exception e){
      logger.error("Error: " + e);
      return -2;
    }
  }

  /**
   * reads the css file to find the text colour
   * @return the text colour
   */
  public String getColour1(){
    try {
      BufferedReader reader = new BufferedReader(new FileReader(filepath));

      while (reader.ready()) {
        String line = reader.readLine();
        if (line.contains("-fx-text-fill:")) {
          line = line.substring(line.length() - 8, line.length() - 1);
          return line;
        }
      }
      reader.close();
      return "-1";
    }
    catch (Exception e){
      logger.error("Error: " + e);
      return "-2";
    }
  }

  /**
   * reads the css file to find the screen colour
   * @return the screen colour
   */
  public String getColour2(){
    try {
      boolean flag = true;
      BufferedReader reader = new BufferedReader(new FileReader(filepath));

      while (reader.ready()) {
        String line = reader.readLine();
        if (flag) {
          if (line.contains(".screen")) {
            flag = false;
          }
        } else {
          if (line.contains("-fx-background-color:")) {
            line = line.substring(line.length() - 8, line.length() - 1);
            return line;
          }
        }
      }
      reader.close();
      return "-1";
    }
    catch (Exception e){
      logger.error("Error: " + e);
      return "-2";
    }
  }

  /**
   * reads the css file to find the button colour
   * @return the button colour
   */
  public String getColour3(){
    try {
      boolean flag = true;
      BufferedReader reader = new BufferedReader(new FileReader(filepath));

      while (reader.ready()) {
        String line = reader.readLine();
        if (flag) {
          if (line.contains(".button")) {
            flag = false;
          }
        } else {
          if (line.contains("-fx-background-color:")) {
            line = line.substring(line.length() - 8, line.length() - 1);
            return line;
          }
        }
      }
      reader.close();
      return "-1";
    }
    catch (Exception e){
      logger.error("Error: " + e);
      return "-2";
    }
  }

  /**
   * Convert a colour to it's corresponding hex value
   * @param colour to convert to val
   * @return hex value of the inputted colour
   */
  public String getHexVal(Color colour){
    return ("#").concat(colour.toString().substring(2,8));
  }
}
