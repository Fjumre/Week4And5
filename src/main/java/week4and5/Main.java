package week4and5;

import io.javalin.Javalin;
import week4and5.model.FileReaderExample;

public class Main {
    public static void main(String[] args) {
        Javalin app = Javalin.create().start(7070);

        app.get("/download", ctx -> FileReaderExample.readFile(ctx));

        System.out.println("Server kører på http://localhost:7070/download");
    }
}
