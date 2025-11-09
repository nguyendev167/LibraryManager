package librarymanager.service;

import librarymanager.model.Book;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class BooksApi {

    public static String API_KEY = ""; // <-- Điền API key Google Books (có thể để trống)

    public static class BookInfo {

        public String title;
        public String authors;
        public String category;
    }

    public static BookInfo fetchByIsbn(String isbn) {
        try {
            String keyParam = (API_KEY == null || API_KEY.isEmpty()) ? "" : "&key=" + API_KEY;
            String url = "https://www.googleapis.com/books/v1/volumes?q=isbn:"
                    + java.net.URLEncoder.encode(isbn, "UTF-8") + keyParam;

            HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(8000);
            c.setReadTimeout(8000);
            c.setRequestMethod("GET");
            if (c.getResponseCode() != 200) {
                return null;
            }

            BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (String line; (line = br.readLine()) != null;) {
                sb.append(line);
            }
            br.close();
            String json = sb.toString();

            String volume = takeBetween(json, "\"volumeInfo\":{", "}", 0);
            if (volume == null) {
                return null;
            }

            BookInfo info = new BookInfo();
            info.title = clean(takeBetween(volume, "\"title\":\"", "\"", 0));

            String authors = takeBetween(volume, "\"authors\":[", "]", 0);
            if (authors != null) {
                info.authors = authors.replace("[", " ").replace("]", " ").replace("\"", " ").trim();
            }
            String cats = takeBetween(volume, "\"categories\":[", "]", 0);
            if (cats != null) {
                info.category = clean(takeBetween(cats, "\"", "\"", 0));
            }
            return info;
        } catch (Exception e) {
            return null;
        }
    }

    public static Book buildBookFromIsbn(String isbn) {
        BookInfo i = fetchByIsbn(isbn);
        if (i == null) {
            return null;
        }
        return new Book(isbn,
                i.title != null ? i.title : "(No title)",
                i.authors != null ? i.authors : "(Unknown)",
                1,
                i.category != null ? i.category : "(Uncategorized)");
    }

    private static String takeBetween(String s, String l, String r, int from) {
        int i = s.indexOf(l, from);
        if (i < 0) {
            return null;
        }
        i += l.length();
        int j = s.indexOf(r, i);
        if (j < 0) {
            return null;
        }
        return s.substring(i, j);
    }
    // Với Jackson

    private static String clean(String s) {
        if (s == null) {
            return null;
        }

        String out = s
                .replace("\\\"", "\"") // \"  -> "
                .replace("\\n", " ") // \n  -> space
                .replace("\\r", " ") // \r  -> space
                .replace("\\t", " ") // \t  -> space
                .replace("\\/", "/");    // \/  -> /

        // gom khoảng trắng thừa rồi trim
        out = out.replaceAll("\\s{2,}", " ").trim();
        return out;
    }

}
