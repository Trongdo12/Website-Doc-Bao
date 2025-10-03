package org.project.backend.website_docbao.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.project.backend.website_docbao.entity.Article;
import org.project.backend.website_docbao.entity.Category;
import org.project.backend.website_docbao.entity.Comment;
import org.project.backend.website_docbao.entity.User;
import org.project.backend.website_docbao.repository.ArticleRepository;
import org.project.backend.website_docbao.repository.CategoryRepository;
import org.project.backend.website_docbao.repository.CommentRepository;
import org.project.backend.website_docbao.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataInitializationService implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ArticleRepository articleRepository;
    private final CommentRepository commentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (shouldInitializeData()) {
            log.info("Initializing sample data...");
            initializeCategories();
            initializeUsers();
            initializeArticles();
            initializeComments();
            log.info("Sample data initialization completed!");
        } else {
            log.info("Data already exists, skipping initialization.");
        }
    }

    private boolean shouldInitializeData() {
        return categoryRepository.count() == 0 && userRepository.count() == 0;
    }

    private void initializeCategories() {
        List<Category> categories = Arrays.asList(
                createCategory("Công nghệ", "cong-nghe", "Tin tức về công nghệ, khoa học và đổi mới"),
                createCategory("Kinh tế", "kinh-te", "Thông tin kinh tế, tài chính và thị trường"),
                createCategory("Thể thao", "the-thao", "Tin tức thể thao trong nước và quốc tế"),
                createCategory("Giải trí", "giai-tri", "Tin tức giải trí, âm nhạc và điện ảnh"),
                createCategory("Sức khỏe", "suc-khoe", "Thông tin về sức khỏe và y tế"),
                createCategory("Đời sống", "doi-song", "Tin tức đời sống xã hội")
        );

        categoryRepository.saveAll(categories);
        log.info("Created {} categories", categories.size());
    }

    private Category createCategory(String name, String slug, String description) {
        Category category = new Category();
        category.setName(name);
        category.setSlug(slug);
        category.setDescription(description);
        return category;
    }

    private void initializeUsers() {
        // Create admin user
        User admin = new User();
        admin.setName("Quản trị viên");
        admin.setEmail("admin@example.com");
        admin.setPassword(passwordEncoder.encode("Admin@123"));
        admin.setRole(User.Role.ADMIN);
        userRepository.save(admin);

        // Create sample users
        List<User> users = Arrays.asList(
                createUser("Nguyễn Văn An", "user1@example.com", "password123"),
                createUser("Trần Thị Bình", "user2@example.com", "password123"),
                createUser("Lê Văn Cường", "user3@example.com", "password123"),
                createUser("Phạm Thị Dung", "user4@example.com", "password123")
        );

        userRepository.saveAll(users);
        log.info("Created admin user and {} sample users", users.size());
    }

    private User createUser(String name, String email, String password) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(User.Role.USER);
        return user;
    }

    private void initializeArticles() {
        List<Category> categories = categoryRepository.findAll();
        List<User> users = userRepository.findAll();
        User admin = userRepository.findByEmail("admin@example.com").orElse(users.get(0));

        List<Article> articles = Arrays.asList(
                createArticle(
                        "Trí tuệ nhân tạo đang thay đổi thế giới như thế nào",
                        "tri-tue-nhan-tao-dang-thay-doi-the-gioi",
                        "AI đang tạo ra những bước đột phá trong nhiều lĩnh vực từ y tế đến giáo dục.",
                        generateLongContent("Trí tuệ nhân tạo", "AI đang phát triển với tốc độ chưa từng có..."),
                        categories.get(0), admin, true
                ),
                createArticle(
                        "Thị trường chứng khoán Việt Nam năm 2024",
                        "thi-truong-chung-khoan-viet-nam-2024",
                        "Phân tích tổng quan về diễn biến thị trường chứng khoán Việt Nam trong năm 2024.",
                        generateLongContent("Thị trường chứng khoán", "Năm 2024 được đánh giá là một năm đầy biến động..."),
                        categories.get(1), admin, true
                ),
                createArticle(
                        "World Cup 2026: Cơ hội nào cho bóng đá Việt Nam",
                        "world-cup-2026-co-hoi-cho-bong-da-viet-nam",
                        "Với việc mở rộng số đội tham dự, World Cup 2026 mở ra cơ hội mới cho bóng đá Việt Nam.",
                        generateLongContent("World Cup 2026", "Với 48 đội tham dự thay vì 32 như trước..."),
                        categories.get(2), users.get(1), true
                ),
                createArticle(
                        "Xu hướng âm nhạc Việt Nam hiện đại",
                        "xu-huong-am-nhac-viet-nam-hien-dai",
                        "Âm nhạc Việt Nam đang có những thay đổi tích cực với sự xuất hiện của nhiều thể loại mới.",
                        generateLongContent("Âm nhạc Việt Nam", "Những năm gần đây, âm nhạc Việt Nam đã có sự đột phá..."),
                        categories.get(3), users.get(2), true
                ),
                createArticle(
                        "Lợi ích của việc tập thể dục thường xuyên",
                        "loi-ich-cua-viec-tap-the-duc-thuong-xuyen",
                        "Tập thể dục đều đặn không chỉ giúp cải thiện sức khỏe thể chất mà còn tốt cho tinh thần.",
                        generateLongContent("Tập thể dục", "Theo các nghiên cứu khoa học mới nhất..."),
                        categories.get(4), users.get(3), true
                ),
                createArticle(
                        "Phong cách sống tối giản trong thời đại số",
                        "phong-cach-song-toi-gian-thoi-dai-so",
                        "Minimalism đang trở thành xu hướng sống được nhiều người trẻ yêu thích.",
                        generateLongContent("Phong cách sống tối giản", "Trong thời đại công nghệ số phát triển..."),
                        categories.get(5), admin, true
                ),
                createArticle(
                        "Blockchain và tương lai của công nghệ tài chính",
                        "blockchain-va-tuong-lai-cong-nghe-tai-chinh",
                        "Công nghệ blockchain đang mở ra những cơ hội mới cho ngành tài chính toàn cầu.",
                        generateLongContent("Blockchain", "Blockchain không chỉ là nền tảng của cryptocurrency..."),
                        categories.get(0), admin, false
                ),
                createArticle(
                        "Khởi nghiệp trong thời đại 4.0",
                        "khoi-nghiep-trong-thoi-dai-4-0",
                        "Những cơ hội và thách thức mà các startup phải đối mặt trong cuộc cách mạng công nghiệp 4.0.",
                        generateLongContent("Khởi nghiệp", "Thời đại 4.0 mang đến nhiều cơ hội..."),
                        categories.get(1), users.get(1), false
                )
        );

        articleRepository.saveAll(articles);
        log.info("Created {} articles", articles.size());
    }

    private Article createArticle(String title, String slug, String summary, String content,
                                Category category, User author, boolean isPublished) {
        Article article = new Article();
        article.setTitle(title);
        article.setSlug(slug);
        article.setSummary(summary);
        article.setContent(content);
        article.setCategory(category);
        article.setAuthor(author);
        article.setIsPublished(isPublished);

        if (isPublished) {
            article.setPublishedAt(LocalDateTime.now().minusDays((long) (Math.random() * 30)));
        }

        return article;
    }

    private String generateLongContent(String topic, String intro) {
        return String.format("""
            <p>%s</p>

            <h2>Giới thiệu chung</h2>
            <p>%s là một chủ đề đang được quan tâm rộng rãi trong cộng đồng. Với sự phát triển không ngừng của công nghệ và xã hội, chúng ta đang chứng kiến những thay đổi đáng kể trong lĩnh vực này.</p>

            <h2>Những điểm nổi bật</h2>
            <p>Theo các chuyên gia, có một số điểm quan trọng cần được chú ý:</p>
            <ul>
                <li>Tác động tích cực đến xã hội và kinh tế</li>
                <li>Những thách thức cần vượt qua</li>
                <li>Cơ hội phát triển trong tương lai</li>
                <li>Vai trò của công nghệ trong việc thúc đẩy tiến bộ</li>
            </ul>

            <h2>Phân tích chi tiết</h2>
            <p>Để hiểu rõ hơn về %s, chúng ta cần xem xét từ nhiều góc độ khác nhau. Từ góc độ kinh tế, điều này mang lại nhiều lợi ích cho sự phát triển bền vững. Về mặt xã hội, nó góp phần cải thiện chất lượng cuộc sống của người dân.</p>

            <p>Các nghiên cứu gần đây cho thấy rằng xu hướng này sẽ tiếp tục phát triển mạnh mẽ trong những năm tới. Điều này đặt ra yêu cầu cao cho việc chuẩn bị nguồn nhân lực và hạ tầng phù hợp.</p>

            <h2>Kết luận</h2>
            <p>Tóm lại, %s đang đóng một vai trò quan trọng trong việc định hình tương lai. Chúng ta cần có những chính sách và chiến lược phù hợp để tận dụng tối đa những cơ hội này đồng thời giảm thiểu các rủi ro có thể xảy ra.</p>

            <p>Để theo dõi những thông tin mới nhất về chủ đề này, bạn đọc hãy tiếp tục quan tâm đến các bài viết trên trang web của chúng tôi.</p>
            """, intro, topic, topic.toLowerCase(), topic.toLowerCase());
    }

    private void initializeComments() {
        List<Article> publishedArticles = articleRepository.findByIsPublishedTrueOrderByPublishedAtDesc(null).getContent();
        List<User> users = userRepository.findAll().stream()
                .filter(user -> user.getRole() == User.Role.USER)
                .toList();

        if (publishedArticles.isEmpty() || users.isEmpty()) {
            return;
        }

        // Create comments for the first few articles
        for (int i = 0; i < Math.min(3, publishedArticles.size()); i++) {
            Article article = publishedArticles.get(i);

            // Create parent comments
            Comment comment1 = createComment(
                    "Bài viết rất hay và bổ ích! Cảm ơn tác giả đã chia sẻ.",
                    article, users.get(0), null
            );

            Comment comment2 = createComment(
                    "Thông tin trong bài viết rất cập nhật và chính xác. Mình sẽ follow để đọc thêm những bài viết khác.",
                    article, users.get(1), null
            );

            commentRepository.saveAll(Arrays.asList(comment1, comment2));

            // Create replies
            if (users.size() > 2) {
                Comment reply = createComment(
                        "Mình cũng đồng ý với ý kiến của bạn. Bài viết thực sự chất lượng!",
                        article, users.get(2), comment1
                );
                commentRepository.save(reply);
            }
        }

        log.info("Created sample comments");
    }

    private Comment createComment(String content, Article article, User user, Comment parent) {
        Comment comment = new Comment();
        comment.setContent(content);
        comment.setArticle(article);
        comment.setUser(user);
        comment.setParent(parent);
        return comment;
    }
}