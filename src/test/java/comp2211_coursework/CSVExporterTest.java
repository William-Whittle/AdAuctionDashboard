package comp2211_coursework;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;

import org.junit.AfterClass;
import org.junit.Test;


public class CSVExporterTest {
    /**
     * Test for CSV Exporter that sets 3 columns and exports into the directory and check if there has been an output.csv
     * file has been made
     */
    private static final String outputFileName = "output.csv";

    @Test
    public void testCSVExport() {
        ArrayList<String> col1 = new ArrayList<>(Arrays.asList("1", "2", "3", "4"));
        ArrayList<String> col2 = new ArrayList<>(Arrays.asList("5", "6", "7", "8"));
        ArrayList<String> col3 = new ArrayList<>(Arrays.asList("9", "10", "11", "12"));

        ArrayList<ArrayList<String>> data = new ArrayList<>();


        data.add(col1);
        data.add(col2);
        data.add(col3);

        ArrayList<String> headers = new ArrayList<>(Arrays.asList("Column1","Column2", "Column3"));
        CSVExporter export = new CSVExporter(outputFileName, data, headers);
        export.exportFile();

        String expected =   "Column1,Column2,Column3\n" +
                            "1,5,9\n" +
                            "2,6,10\n" +
                            "3,7,11\n" +
                            "4,8,12\n";
        // this creates a path for the file output.csv and we
        try{
            String content = Files.readString(Paths.get(outputFileName), StandardCharsets.UTF_8);
            assertEquals("CSV file content should match expected output", expected, content);
        } catch (IOException e) {
            e.printStackTrace();
            fail("IOException while reading the CSV file");
        }
    }

    /**
     * After class to clean up the outputted csv file so not to clutter the directory
     */
    @AfterClass
    public static void cleanup() {
        try {
            Files.deleteIfExists(Paths.get(outputFileName));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
