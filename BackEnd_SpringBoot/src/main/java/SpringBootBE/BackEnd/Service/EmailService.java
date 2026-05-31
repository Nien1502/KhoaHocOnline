package SpringBootBE.BackEnd.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import java.util.List;

/**
 * Gửi email thông báo qua SMTP.
 * Đặt app.mail.enabled=true và cấu hình SMTP trong application.properties để bật.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final boolean enabled;
    private final String from;
    private final String frontendUrl;

    public EmailService(JavaMailSender mailSender,
                        @Value("${app.mail.enabled:false}") boolean enabled,
                        @Value("${app.mail.from:no-reply@khoahoconl.com}") String from,
                        @Value("${app.frontend.url:http://localhost:5000}") String frontendUrl) {
        this.mailSender   = mailSender;
        this.enabled      = enabled;
        this.from         = from;
        this.frontendUrl  = frontendUrl;
    }

    // ----------------------------------------------------------------
    // 1. Đăng ký thành công
    // ----------------------------------------------------------------
    public void sendWelcomeEmail(String to, String username) {
        if (!enabled) { log.info("[EMAIL disabled] Welcome -> {}", to); return; }

        String subject = "Chào mừng bạn đến với KhoaHocOnl!";
        String html = """
            <div style="font-family:Arial,sans-serif;max-width:600px;margin:auto;padding:24px;border:1px solid #e0e0e0;border-radius:8px">
              <h2 style="color:#1a5276">Chào mừng %s!</h2>
              <p>Tài khoản của bạn trên <strong>KhoaHocOnl</strong> đã được tạo thành công.</p>
              <p>Bắt đầu khám phá hàng trăm khóa học chất lượng ngay hôm nay!</p>
              <a href="%s/menu.html"
                 style="display:inline-block;background:#1a5276;color:#fff;padding:12px 24px;
                        border-radius:6px;text-decoration:none;margin-top:16px">
                Vào học ngay
              </a>
              <hr style="margin-top:32px;border:none;border-top:1px solid #e0e0e0"/>
              <p style="color:#888;font-size:12px">KhoaHocOnl — Học mọi lúc, mọi nơi</p>
            </div>
            """.formatted(username, frontendUrl);

        send(to, subject, html);
    }

    // ----------------------------------------------------------------
    // 2. Thanh toán thành công
    // ----------------------------------------------------------------
    public void sendPaymentSuccessEmail(String to, String username, List<String> courseNames, long totalAmount) {
        if (!enabled) { log.info("[EMAIL disabled] PaymentSuccess -> {}", to); return; }

        String courseList = courseNames.stream()
                .map(n -> "<li>" + n + "</li>")
                .reduce("", String::concat);

        String subject = "Thanh toán thành công — KhoaHocOnl";
        String html = """
            <div style="font-family:Arial,sans-serif;max-width:600px;margin:auto;padding:24px;border:1px solid #e0e0e0;border-radius:8px">
              <h2 style="color:#1a5276">Xác nhận thanh toán</h2>
              <p>Chào <strong>%s</strong>,</p>
              <p>Thanh toán của bạn đã được xác nhận thành công.</p>
              <h3 style="color:#1a5276">Khóa học đã mua:</h3>
              <ul>%s</ul>
              <p><strong>Tổng tiền:</strong> %,d đ</p>
              <a href="%s/course.html"
                 style="display:inline-block;background:#1a5276;color:#fff;padding:12px 24px;
                        border-radius:6px;text-decoration:none;margin-top:16px">
                Bắt đầu học
              </a>
              <hr style="margin-top:32px;border:none;border-top:1px solid #e0e0e0"/>
              <p style="color:#888;font-size:12px">KhoaHocOnl — Học mọi lúc, mọi nơi</p>
            </div>
            """.formatted(username, courseList, totalAmount, frontendUrl);

        send(to, subject, html);
    }

    // ----------------------------------------------------------------
    // 3. Hoàn thành khóa học — có chứng chỉ
    // ----------------------------------------------------------------
    public void sendCertificateEmail(String to, String username, String courseName, Integer enrollmentId) {
        if (!enabled) { log.info("[EMAIL disabled] Certificate -> {}", to); return; }

        String certUrl = frontendUrl + "/profile.html";
        String subject = "Chúc mừng hoàn thành khóa học — " + courseName;
        String html = """
            <div style="font-family:Arial,sans-serif;max-width:600px;margin:auto;padding:24px;border:1px solid #e0e0e0;border-radius:8px">
              <h2 style="color:#1a5276">Chúc mừng %s!</h2>
              <p>Bạn đã hoàn thành khóa học <strong>%s</strong> thành công!</p>
              <p>Chứng chỉ hoàn thành của bạn đã sẵn sàng để tải về.</p>
              <a href="%s"
                 style="display:inline-block;background:#b48c14;color:#fff;padding:12px 24px;
                        border-radius:6px;text-decoration:none;margin-top:16px">
                Tải chứng chỉ
              </a>
              <hr style="margin-top:32px;border:none;border-top:1px solid #e0e0e0"/>
              <p style="color:#888;font-size:12px">KhoaHocOnl — Học mọi lúc, mọi nơi</p>
            </div>
            """.formatted(username, courseName, certUrl);

        send(to, subject, html);
    }

    // ----------------------------------------------------------------
    // Internal
    // ----------------------------------------------------------------
    private void send(String to, String subject, String htmlBody) {
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(msg);
            log.info("Email sent -> {} [{}]", to, subject);
        } catch (Exception e) {
            log.error("Không thể gửi email đến {}: {}", to, e.getMessage());
        }
    }
}
