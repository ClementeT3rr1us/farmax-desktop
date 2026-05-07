package backend;

// MultipartBodyPublisher.java
import java.io.*;
import java.net.http.HttpRequest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class MultipartBodyPublisher {
    private static final String CRLF = "\r\n";
    private final String boundary;
    private final List<byte[]> parts = new ArrayList<>();

    public MultipartBodyPublisher() {
        this.boundary = UUID.randomUUID().toString();
    }

    public String getBoundary() { return boundary; }

    public void addPart(String name, String value) throws IOException {
        String part = "--" + boundary + CRLF +
                "Content-Disposition: form-data; name=\"" + name + "\"" + CRLF + CRLF +
                value + CRLF;
        parts.add(part.getBytes("UTF-8"));
    }

    public void addFilePart(String name, Path path) throws IOException {
        String filename = path.getFileName().toString();
        String mime = Files.probeContentType(path);
        if (mime == null) mime = "application/octet-stream";

        String header = "--" + boundary + CRLF +
                "Content-Disposition: form-data; name=\"" + name + "\"; filename=\"" + filename + "\"" + CRLF +
                "Content-Type: " + mime + CRLF + CRLF;

        byte[] headerBytes = header.getBytes("UTF-8");
        byte[] fileBytes = Files.readAllBytes(path);
        byte[] tail = CRLF.getBytes("UTF-8");

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(headerBytes);
        out.write(fileBytes);
        out.write(tail);
        parts.add(out.toByteArray());
    }

    public HttpRequest.BodyPublisher build() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] p : parts) out.write(p);
        String end = "--" + boundary + "--" + CRLF;
        out.write(end.getBytes("UTF-8"));
        byte[] body = out.toByteArray();
        return HttpRequest.BodyPublishers.ofByteArray(body);
    }
}