package comp2211_coursework;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javafx.scene.paint.Color;
import org.junit.Before;
import org.junit.Test;

public class CSSUpdaterTest {

  private CSSUpdater updater;

  private String testFileContent1;

  private String testFileContent2;

  @Before
  public void setup(){
    updater = new CSSUpdater();
    try {
      testFileContent1 = Files.readString(Path.of("cssTest1.css"), StandardCharsets.UTF_8);
      testFileContent2 = Files.readString(Path.of("cssTest2.css"), StandardCharsets.UTF_8);
    }
    catch (Exception e){
      e.printStackTrace();
    }
  }

  @Test
  public void testFileExists(){
    try {
      updater.updateTextSize(24);

      File file = new File("Screen.css");

      assertTrue("File should exist", file.exists());
    }
    catch (Exception e){
      e.printStackTrace();
      fail("Error: " + e);
    }
  }

  @Test
  public void testTextSizeChange(){
    try {
      updater.updateTextSize(24);
      updater.updateTextSize(16);

      String fileContent = Files.readString(Path.of("Screen.css"), StandardCharsets.UTF_8);

      assertEquals("Files should be equal", testFileContent1, fileContent);
    }
    catch (Exception e){
      e.printStackTrace();
      fail("Error: " + e);
    }
  }

  @Test
  public void testColourChange(){
    try {
      updater.updateColours(Color.valueOf("#000000"), Color.valueOf("#ffffff"), Color.valueOf("#808080"));
      updater.updateColours(Color.valueOf("#000000"), Color.valueOf("#ffffff"), Color.valueOf("#ffffff"));

      String fileContent = Files.readString(Path.of("Screen.css"), StandardCharsets.UTF_8);

      assertEquals("Files should be equal", testFileContent2, fileContent);
    }
    catch (Exception e){
      e.printStackTrace();
      fail("Error: " + e);
    }
  }

  @Test
  public void testGetHexVal(){
    String val = updater.getHexVal(Color.WHITE);
    assertEquals("Values should be equal", "#ffffff", val);
  }

}
