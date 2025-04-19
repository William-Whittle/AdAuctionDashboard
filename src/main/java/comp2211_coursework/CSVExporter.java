package comp2211_coursework;

import java.io.FileWriter;
import java.util.ArrayList;

public class CSVExporter {

  private String fileName;
  private FileWriter fileWriter;

  private ArrayList<ArrayList<?>> data;
  private ArrayList<String> headers;

  public CSVExporter(String fileName, ArrayList<ArrayList<String>> data, ArrayList<String> headers){
    this.fileName = fileName;
    this.data = new ArrayList<>(data);
    this.headers = headers;
  }
  public void exportFile(){
    try{
      fileWriter = new FileWriter(fileName);
      for(int i = 0; i < headers.size(); i++) {
        fileWriter.write(headers.get(i));
        if(i < headers.size() - 1) {
          fileWriter.write(",");
        }
      }
      fileWriter.write("\n");

      for (int i = 0; i < data.get(0).size(); i++){
        for (int j = 0; j < data.size(); j++){
          fileWriter.write(String.valueOf(data.get(j).get(i)));
          if (j != data.size() - 1){
            fileWriter.write(",");
          }
        }
        fileWriter.write("\n");
      }
      fileWriter.close();
    }
    catch (Exception e){
      e.printStackTrace();
    }
  }
}