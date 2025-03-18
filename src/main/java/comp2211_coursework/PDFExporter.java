package comp2211_coursework;

import com.itextpdf.text.Document;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.pdf.PdfWriter;
import javafx.print.PrinterJob;
import javafx.scene.Node;
import javafx.stage.Stage;

import java.io.FileOutputStream;
import java.util.ArrayList;

public class PDFExporter {

  public static void exportFile(Stage mainStage, Node node){
    PrinterJob job = PrinterJob.createPrinterJob();
    if (job != null) {
      job.showPrintDialog(mainStage);
      boolean success = job.printPage(node);
      if (success) {
        job.endJob();
      }
    }
  }

}
