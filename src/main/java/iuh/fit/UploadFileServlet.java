package iuh.fit;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Collection;

@WebServlet(name = "uploadFileServlet", value = "/upload-file-servlet")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 2,  // 2MB
        maxFileSize = 1024 * 1024 * 10,       // 10MB
        maxRequestSize = 1024 * 1024 * 50     // 50MB
)
public class UploadFileServlet extends HttpServlet {

    // Thư mục lưu file (có thể thay đổi theo nhu cầu)
    private static final String UPLOAD_DIRECTORY = "uploads";
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        try {
            // Tạo thư mục upload nếu chưa tồn tại
            String uploadPath = getServletContext().getRealPath("") + File.separator + UPLOAD_DIRECTORY;
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // Lấy tất cả các file parts
            Collection<Part> parts = req.getParts();
            int fileCount = 0;
            StringBuilder uploadedFiles = new StringBuilder();

            for (Part part : parts) {
                if (part.getName().equals("files") && part.getSize() > 0) {
                    String fileName = part.getSubmittedFileName();

                    if (fileName != null && !fileName.trim().isEmpty()) {
                        // Tạo tên file unique để tránh trùng lặp
                        String uniqueFileName = System.currentTimeMillis() + "_" + fileName;

                        // Đường dẫn đầy đủ để lưu file
                        Path filePath = Paths.get(uploadPath, uniqueFileName);

                        // Lưu file
                        try (InputStream fileContent = part.getInputStream()) {
                            Files.copy(fileContent, filePath, StandardCopyOption.REPLACE_EXISTING);
                        }

                        fileCount++;
                        uploadedFiles.append("<li>").append(fileName)
                                .append(" (Lưu thành: ").append(uniqueFileName)
                                .append(", Size: ").append(formatFileSize(part.getSize()))
                                .append(")</li>");

                        System.out.println("Saved file: " + uniqueFileName + " to " + uploadPath);
                    }
                }
            }

            out.println("<html>");
            out.println("<head>");
            out.println("<title>Upload Result</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; margin: 40px; }");
            out.println("h2 { color: #4CAF50; }");
            out.println("ul { background-color: #f9f9f9; padding: 20px; border-radius: 5px; }");
            out.println("</style>");
            out.println("</head>");
            out.println("<body>");

            if (fileCount > 0) {
                out.println("<h2>✅ Upload thành công!</h2>");
                out.println("<p><strong>Đã upload " + fileCount + " file(s) vào thư mục: " + UPLOAD_DIRECTORY + "</strong></p>");
                out.println("<h3>Danh sách file đã upload:</h3>");
                out.println("<ul>" + uploadedFiles.toString() + "</ul>");
            } else {
                out.println("<h2>⚠️ Không có file nào được chọn!</h2>");
                out.println("<p>Vui lòng chọn ít nhất 1 file để upload.</p>");
            }

            out.println("<br><a href='uploadFile.html' style='background-color: #008CBA; color: white; padding: 10px 20px; text-decoration: none; border-radius: 4px;'>Upload thêm file</a>");
            out.println("</body>");
            out.println("</html>");

        } catch (Exception e) {
            out.println("<html><body>");
            out.println("<h2 style='color: red;'>❌ Lỗi upload: " + e.getMessage() + "</h2>");
            out.println("<p>Chi tiết lỗi: " + e.toString() + "</p>");
            out.println("<a href='uploadFile.html'>Thử lại</a>");
            out.println("</body></html>");
            e.printStackTrace(); // Log lỗi để debug
        } finally {
            out.close();
        }
    }

    // Helper method để format file size
    private String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.1f KB", size / 1024.0);
        return String.format("%.1f MB", size / (1024.0 * 1024.0));
    }
}