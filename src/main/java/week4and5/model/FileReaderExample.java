package week4and5.model;

import io.javalin.http.Context;

import java.io.*;
import java.net.URL;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.IntStream;

public class FileReaderExample {

    // Kolonner (0-indekseret): AL=37, AM=38.
    private static final int COL_PRIMARY = 37;
    private static final int COL_FALLBACK = 38;
    private static final int MAX_THREADS = 6; // Antal tråde, du kan selv ændre det til det antal du vil have

    public static void readFile(Context ctx) {

        // Dynamisk sti - virker uanset hvor programmet kører fra
        String base = System.getProperty("user.dir");
        String csvPath = base + "/src/data/GRI_2017_2020.csv";
        Path outDir = Paths.get(base, "output", "pdf");

        //Hvis mappen ikke findes til de Downloadet PDF så bliver den skabt her
        try { Files.createDirectories(outDir); } catch (IOException ignored) {}

        String[] primary = ReadCol(COL_PRIMARY, csvPath, ",");
        String[] fallback = ReadCol(COL_FALLBACK, csvPath, ",");

        // Trådsikker statusopsamling
        ConcurrentLinkedQueue<String> status = new ConcurrentLinkedQueue<>();

        // Parallel, så den downloader flere filer samtidig
        ForkJoinPool pool = new ForkJoinPool(MAX_THREADS);
        try{
        pool.submit(() ->
        IntStream.range(0, primary.length).parallel().forEach(i -> {
            String url = safeGet(primary, i);
            String alt = safeGet(fallback, i);

            String fileName = suggestFileName(url != null ? url : alt, i);
            Path target = outDir.resolve(fileName);

            boolean ok = false;
            if (isNonEmpty(url)) ok = download(url, target);
            if (!ok && isNonEmpty(alt)) ok = download(alt, target);

            status.add((ok ? "Downloadet: " : "Ikke downloadet: ") + fileName);
        })
       ).join(); // Venter på at alle tråde er bliver færdige
        } finally {
                pool.shutdown();
            }

            // Rækkefølgen i status kan være anderledes på grund af parallel
        ctx.result(String.join("\n", status));
    }

    public static String[] ReadCol(int col, String filePath, String delimiter){

        List<String> out = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line; // Bruges til at gemme hver linje, mens filen bliver læst
            while ((line = br.readLine()) != null) {
                String[] fields = line.split(delimiter, -1);
                out.add(fields.length > col ? fields[col] : "");
            }
        } catch (IOException e) {
            throw new RuntimeException("Fejl ved læsning af fil: " + filePath, e);
        }
        return out.toArray(new String[0]);
    }


    private static boolean download(String urlStr, Path target) {
        if (!isNonEmpty(urlStr)) return false;
        if (Files.exists(target)) return true; // skipper hvis den allerede er hentet
        try (InputStream in = new URL(urlStr.trim()).openStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static String suggestFileName(String url, int index) {
        if (isNonEmpty(url)) {
            try {
                String path = new URL(url.trim()).getPath();
                String name = path.substring(path.lastIndexOf('/') + 1);
                if (!name.toLowerCase().endsWith(".pdf")) name += ".pdf";
                return name.replaceAll("[<>:\"/\\\\|?*]", "_");
            } catch (Exception ignored) {}
        }
        return "report_" + (index + 1) + ".pdf";
    }

    // Tjekker om feltet eksistere og ikke bare er tom
    private static boolean isNonEmpty(String s) {
        return s != null && !s.isBlank();
    }

    // Tjekker om man vil få en fejl ved hentning af info, altså om der er noget der kan hentes, ikke Null
    private static String safeGet(String[] arr, int i) {
        return (arr != null && i < arr.length) ? arr[i] : null;
    }
}
