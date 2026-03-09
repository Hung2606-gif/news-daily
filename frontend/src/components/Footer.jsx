import { Link } from "react-router-dom";
import { topicToSlug } from "../utils/topics";

const footerColumns = [
  ["Thời sự", "Thế giới", "Kinh doanh", "Khoa học công nghệ"],
  ["Giải trí", "Thể thao", "Giáo dục", "Sức khỏe"],
  ["Du lịch", "Pháp luật","Xe"],
];

const Footer = () => {
  return (
    <footer className="site-footer">
      <div className="footer-top">
        <div className="footer-grid">
          {footerColumns.map((col, idx) => (
            <div key={idx} className="footer-col">
              {col.map((item) => (
                <Link key={item} to={`/topics/${topicToSlug(item)}`} className="footer-link">
                  {item}
                </Link>
              ))}
            </div>
          ))}

          <div className="footer-contact">
            <p className="contact-title">Liên hệ</p>
            <p className="hotline">0986.266.206</p>
            <p className="muted">(Hà Nội)</p>
            <p className="hotline">082.222.6666</p>
            <p className="muted">(TP.HCM)</p>
          </div>
        </div>
      </div>

      <div className="newsletter-box">
        <div>
          <p className="newsletter-label">Fordly Newsletter</p>
          <h3>Nhận tin tổng hợp mỗi ngày</h3>
          <p>Tin nhanh, ngắn gọn, gửi vào email của bạn.</p>
        </div>
      </div>

      <div className="footer-bottom">
        <div className="footer-brand">
          <span className="logo-badge">F</span>
          <span className="logo-text">ordly</span>
        </div>
        <p className="footer-meta">(c) 2026 Fordly. All rights reserved.</p>
      </div>
    </footer>
  );
};

export default Footer;
