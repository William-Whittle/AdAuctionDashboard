package comp2211_coursework;

import com.itextpdf.text.Document;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.pdf.PdfWriter;
import javafx.geometry.Insets;
import javafx.print.*;
import javafx.scene.Node;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.BorderPane;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;

import java.io.FileOutputStream;
import java.util.ArrayList;

public class PDFExporter {

  public static void exportFile(Stage mainStage, BorderPane pane){
    Node node = pane.getCenter();
    if (node == null) return;
    PrinterJob job = PrinterJob.createPrinterJob();
    if (job != null) {
      job.showPrintDialog(mainStage);

      PageLayout pageLayout = job.getJobSettings().getPageLayout();
      double printableWidth = pageLayout.getPrintableWidth();

      node.getTransforms().clear();

      double scaleX = printableWidth / node.getBoundsInParent().getWidth();

      // Apply scaling
      Scale scaleTransform = new Scale(scaleX, scaleX);
      node.getTransforms().add(scaleTransform);

      boolean success = job.printPage(node);
      if (success) {
        job.endJob();
      }
    }
  }

}
