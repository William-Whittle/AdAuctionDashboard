package comp2211_coursework;

import com.itextpdf.text.Document;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.FileOutputStream;
import java.util.ArrayList;

public class PDFExporter {

  private String fileName;
  private ArrayList<String> images = new ArrayList<>();
  Image image;

  public PDFExporter(String fileName, ArrayList<String> images){
    this.fileName = fileName;
    this.images = images;
  }

  public void exportFile(){
    try{
      Document document = new Document(PageSize.A4);
      PdfWriter.getInstance(document, new FileOutputStream(fileName));
      document.open();

      for (String path : images){
        image = Image.getInstance(path);
        document.add(image);
      }

      document.close();
    }
    catch (Exception e){}
  }

}
