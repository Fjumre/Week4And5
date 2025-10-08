package week4and5.model;

import io.javalin.http.Context;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.Map;
import java.util.ArrayList;

public class FileReaderExample {

    public static void readFile(Context ctx) {
        String[] urlPDF = ReadCol(38, "C:\\Users\\SPAC-49\\Downloads\\GRI_2017_2020 (1)(0)", ",");
        BufferedReader bufferedReader = null;
        StringBuilder content = new StringBuilder();

        for (int i = 0; i < urlPDF.length; i++) {
            System.out.println(urlPDF[i]);
        }


    }
    public static String[] ReadCol(int col, String filePath, String delimiter){
        String urlPDF[];
        String line;
        ArrayList<String> colURL= new ArrayList<>();

        try {
            FileReader fileReader= new FileReader(filePath);
            BufferedReader bufferedReader= new BufferedReader(fileReader);

            while ((line= bufferedReader.readLine()) != null){
                urlPDF = line.split(delimiter);
                colURL.add(urlPDF[col]);
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return colURL.toArray(new String[0]);
    }
}
