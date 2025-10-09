package week4and5.model;

import io.javalin.http.Context;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

public class FileReaderExample {

    public static void readFile(Context ctx) {
        // Dynamisk sti - virker uanset hvor programmet kører fra
        String basePath = System.getProperty("user.dir");
        String filePath = basePath + "/src/data/GRI_2017_2020.csv";

        String[] urlPDF = ReadCol(37, filePath, ",");

        // Print til konsol (debug)
        for (String url : urlPDF) {
            System.out.println(url);
        }
        

        ctx.result(String.join("\n", urlPDF));

    }
    public static String[] ReadCol(int col, String filePath, String delimiter){
        String urlPDF[];
        String line;
        List<String> colURL= new ArrayList<>();

        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(filePath))) {
            while ((line = bufferedReader.readLine()) != null) {
                urlPDF = line.split(delimiter);
                if (urlPDF.length > col) {
                    colURL.add(urlPDF[col]);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Fejl ved læsning af fil: " + filePath, e);
        }
        return colURL.toArray(new String[0]);
    }
}
