# NewsPortal - Hệ thống CMS Đọc Báo

NewsPortal là một ứng dụng web quản lý nội dung (CMS) đơn giản được xây dựng bằng Spring Boot 3, cung cấp chức năng đọc báo cơ bản với hai vai trò chính: Guest/User và Admin.

## 🚀 Tính năng chính

### Dành cho Guest/User:
- ✅ Xem danh sách bài viết mới nhất (có phân trang)
- ✅ Xem bài viết theo danh mục
- ✅ Xem chi tiết bài viết
- ✅ Tìm kiếm bài viết theo tiêu đề và nội dung
- ✅ Đăng ký và đăng nhập tài khoản
- ✅ Bình luận trên bài viết (sau khi đăng nhập)
- ✅ Trả lời bình luận

### Dành cho Admin:
- ✅ CRUD Bài viết (tạo, đọc, cập nhật, xóa)
- ✅ CRUD Danh mục
- ✅ Xem và quản lý danh sách người dùng
- ✅ Quản lý trạng thái xuất bản bài viết

## 🛠 Công nghệ sử dụng

- **Backend:** Spring Boot 3, Spring Security, Spring Data JPA
- **Template Engine:** Thymeleaf
- **Database:** MySQL 8
- **Build Tool:** Maven
- **Frontend:** HTML5, CSS3, JavaScript (vanilla)
- **Security:** BCrypt Password Encoding, Form-based Authentication

## 📋 Yêu cầu hệ thống

- Java 17 hoặc cao hơn
- MySQL 8.0 hoặc cao hơn
- Maven 3.6 hoặc cao hơn

## 🔧 Cài đặt và chạy ứng dụng

### 1. Clone repository
```bash
git clone <repository-url>
cd NewsPortal
```

### 2. Cấu hình Database
Tạo database MySQL:
```sql
CREATE DATABASE news_portal;
```

### 3. Cấu hình application.properties
Cập nhật file `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/news_portal?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_password
```

### 4. Chạy ứng dụng
```bash
mvn spring-boot:run
```

Hoặc:
```bash
mvn clean package
java -jar target/Website_DocBao-0.0.1-SNAPSHOT.jar
```

### 5. Truy cập ứng dụng
- **Trang web:** http://localhost:8080
- **Trang admin:** http://localhost:8080/admin (cần đăng nhập với quyền admin)

## 👤 Tài khoản mặc định

Sau khi khởi chạy ứng dụng lần đầu, hệ thống sẽ tự động tạo dữ liệu mẫu bao gồm:

### Tài khoản Admin:
- **Email:** admin@example.com
- **Mật khẩu:** Admin@123

### Tài khoản User mẫu:
- **Email:** user1@example.com, user2@example.com, user3@example.com, user4@example.com
- **Mật khẩu:** password123

## 📊 Cấu trúc Database

### Bảng chính:
- **categories:** Danh mục bài viết
- **users:** Người dùng (USER, ADMIN)
- **articles:** Bài viết
- **comments:** Bình luận (hỗ trợ reply)

### Mối quan hệ:
- User 1-n Article (tác giả)
- Category 1-n Article
- Article 1-n Comment
- User 1-n Comment
- Comment 1-n Comment (self-reference cho reply)

## 🌐 API Endpoints

### Public Endpoints:
- `GET /` - Trang chủ
- `GET /category/{slug}` - Danh sách bài viết theo danh mục
- `GET /article/{slug}` - Chi tiết bài viết
- `GET /search?q=...` - Tìm kiếm bài viết
- `GET /login` - Trang đăng nhập
- `GET /register` - Trang đăng ký

### Authenticated Endpoints:
- `POST /article/{slug}/comments` - Tạo bình luận

### Admin Endpoints:
- `GET /admin/articles` - Quản lý bài viết
- `GET /admin/categories` - Quản lý danh mục
- `GET /admin/users` - Quản lý người dùng

## 🧪 Chạy Test

```bash
mvn test
```

## 🎨 Giao diện

### Trang chủ:
![Homepage](docs/images/homepage.png)

### Chi tiết bài viết:
![Article Detail](docs/images/article-detail.png)

### Trang admin:
![Admin Panel](docs/images/admin-panel.png)

### Trang đăng nhập:
![Login Page](docs/images/login-page.png)

## 📝 Cấu trúc thư mục

```
src/
├── main/
│   ├── java/org/project/backend/website_docbao/
│   │   ├── config/          # Cấu hình Spring Security
│   │   ├── controller/      # Controllers (Public, Auth, Admin)
│   │   ├── dto/            # Data Transfer Objects
│   │   ├── entity/         # JPA Entities
│   │   ├── repository/     # JPA Repositories
│   │   └── service/        # Business Logic Services
│   └── resources/
│       ├── static/         # CSS, JS, Images
│       └── templates/      # Thymeleaf Templates
└── test/                   # Unit Tests
```

## 🔐 Bảo mật

- Mật khẩu được mã hóa bằng BCrypt
- Spring Security với form-based authentication
- Session-based authentication
- CSRF protection được bật
- Role-based access control (USER, ADMIN)

## 🚀 Tính năng nâng cao

- Responsive design cho mobile
- Auto-save draft trong admin panel
- Image preview trong form
- Pagination cho danh sách bài viết
- Search functionality với LIKE query
- Hierarchical comments (reply to comment)
- Auto-generated slug from title

## 📈 Phát triển tiếp theo

- [ ] Rich text editor (WYSIWYG)
- [ ] Upload và quản lý file ảnh
- [ ] Email notifications
- [ ] Social login (Google, Facebook)
- [ ] REST API cho mobile app
- [ ] Elasticsearch cho tìm kiếm nâng cao
- [ ] Redis cache
- [ ] Docker deployment

## 🤝 Đóng góp

1. Fork repository
2. Tạo feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Tạo Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 📞 Liên hệ

- **Developer:** Your Name
- **Email:** your.email@example.com
- **GitHub:** https://github.com/yourusername

---

**Note:** Đây là một dự án demo/học tập. Trong môi trường production cần bổ sung thêm các tính năng bảo mật và tối ưu hóa hiệu suất.