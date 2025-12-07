package com.mycompany.footballcrawler;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

public class FootballCrawler {

    // Cấu hình Database (Sửa lại pass nếu cần)
    static final String DB_URL = "jdbc:mysql://localhost:3306/student_db"; 
    static final String USER = "root";
    static final String PASS = "***REMOVED***"; 

    public static void main(String[] args) {
        // 1. Fix lỗi hiển thị tiếng Việt trên Console
        try {
            System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8.name()));
        } catch (Exception e) {
            e.printStackTrace();
        }

        String url = "https://vnexpress.net/the-thao";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            // 2. Kết nối Database trước
            conn = DriverManager.getConnection(DB_URL, USER, PASS);
            System.out.println("=> Kết nối Database thành công!");
            
            // Chuẩn bị câu lệnh INSERT
            String sql = "INSERT INTO news (title, link) VALUES (?, ?)";
            pstmt = conn.prepareStatement(sql);

            // 3. Bắt đầu Cào dữ liệu
            System.out.println("=> Đang cào dữ liệu từ: " + url);
            Document doc = Jsoup.connect(url).userAgent("Mozilla/5.0").timeout(5000).get();
            
            // Lấy các thẻ tin tức (bao gồm cả tin chính và phụ)
            Elements newsHeadlines = doc.select(".title-news a");

            int count = 0;
            for (Element headline : newsHeadlines) {
                String title = headline.text();
                String link = headline.attr("href");

                // Lọc bớt tin rác (tin quá ngắn hoặc không có nội dung)
                if (title.length() > 10 && !link.contains("#")) {
                    
                    // 4. Lưu vào Database
                    pstmt.setString(1, title);
                    pstmt.setString(2, link);
                    pstmt.executeUpdate(); // Thực thi lệnh lưu

                    System.out.println("Đã lưu: " + title);
                    count++;
                }
            }
            
            System.out.println("--------------------------------");
            System.out.println("=> HOÀN TẤT! Đã lưu tổng cộng " + count + " tin vào MySQL.");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // Đóng kết nối
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {}
        }
    }
}