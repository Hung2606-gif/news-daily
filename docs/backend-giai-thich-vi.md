# Giai thich backend (Tieng Viet)

Tai lieu nay duoc tao tu ma nguon src/main/java, giai thich vai tro cua tung class va method.

## AdminArticleController

- File: src/main/java/com/example/news_daily/article/controller/AdminArticleController.java
- Loai: class
- Vai tro: Nhan request HTTP, validate dau vao co ban va goi service de xu ly nghiep vu.

### Method
- create(@RequestBody ArticleRequest request, Authentication authentication): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.
- delete(@PathVariable Long id): Xoa du lieu hoac don trang thai khong con hieu luc.
- getAll(): Lay/tra cuu du lieu can thiet cho luong xu ly.
- mapToResponse(Article article): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.
- create(...): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.

## ArticleController

- File: src/main/java/com/example/news_daily/article/controller/ArticleController.java
- Loai: class
- Vai tro: Nhan request HTTP, validate dau vao co ban va goi service de xu ly nghiep vu.

### Method
- getAll(): Lay/tra cuu du lieu can thiet cho luong xu ly.
- getDetail(@PathVariable Long id): Lay/tra cuu du lieu can thiet cho luong xu ly.
- mapToResponse(Article article): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.

## VnExpressCrawlerController

- File: src/main/java/com/example/news_daily/article/crawler/controller/VnExpressCrawlerController.java
- Loai: class
- Vai tro: Nhan request HTTP, validate dau vao co ban va goi service de xu ly nghiep vu.

### Method
- crawlVnExpress(...): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.

## CrawlResultResponse

- File: src/main/java/com/example/news_daily/article/crawler/dto/CrawlResultResponse.java
- Loai: class
- Vai tro: Mo ta du lieu truyen qua API giua client va backend.

### Method
- (Khong co method dang ke trong file nay.)

## VnExpressCrawlerJob

- File: src/main/java/com/example/news_daily/article/crawler/job/VnExpressCrawlerJob.java
- Loai: class
- Vai tro: Phuc vu chuc nang crawl tin tuc va dong bo du lieu bai viet.

### Method
- crawlOnSchedule(): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.

## VnExpressCrawlerServiceImpl

- File: src/main/java/com/example/news_daily/article/crawler/service/impl/VnExpressCrawlerServiceImpl.java
- Loai: class
- Vai tro: Chua nghiep vu chinh cua module, phoi hop repository/event/security de hoan thanh luong xu ly.

### Method
- crawlLatest(int limit): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.
- fetchCandidateUrls(int requested): Lay/tra cuu du lieu can thiet cho luong xu ly.
- fetchRefreshCandidatesFromDatabase(int requested): Lay/tra cuu du lieu can thiet cho luong xu ly.
- connect(String url): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- resolveCrawlerAuthor(): Lay/tra cuu du lieu can thiet cho luong xu ly.
- normalizeArticleUrl(String rawUrl): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.
- extractTitle(Document doc): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.
- extractTopic(Document doc): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.
- extractThumbnail(Document doc): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.
- extractContent(Document doc): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.
- sanitizeLimit(int limit): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.
- isBlank(String value): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- firstNonBlank(String... values): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- isCorruptedArticle(Article article): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- needsRefresh(Article article): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- extractSourceIdSuffix(String sourceUrl): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.
- normalizeText(String value): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.
- isFromVnExpress(Article article): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- appendParagraphBlock(StringBuilder contentBuilder, Set<String> seenParagraphs, String text, boolean allowShort): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- appendImageBlock(StringBuilder contentBuilder, String imageUrl): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- extractImageUrl(Element scope): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.
- containsImageTag(String html): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- looksBlocked(Document doc): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- isReadMoreText(String text): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- imageFigureHtml(String imageUrl): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- escapeHtml(String value): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- firstNonNull(Element... elements): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- ExtractedContent(String contentHtml, String firstImageUrl): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.

## VnExpressCrawlerService

- File: src/main/java/com/example/news_daily/article/crawler/service/VnExpressCrawlerService.java
- Loai: interface
- Vai tro: Khai bao contract (hanh vi) cua service de cac tang khac goi thong nhat.

### Method
- crawlLatest(int limit): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.

## ArticleRequest

- File: src/main/java/com/example/news_daily/article/dto/ArticleRequest.java
- Loai: class
- Vai tro: Mo ta du lieu truyen qua API giua client va backend.

### Method
- (Khong co method dang ke trong file nay.)

## ArticleResponse

- File: src/main/java/com/example/news_daily/article/dto/ArticleResponse.java
- Loai: class
- Vai tro: Mo ta du lieu truyen qua API giua client va backend.

### Method
- (Khong co method dang ke trong file nay.)

## Article

- File: src/main/java/com/example/news_daily/article/entity/Article.java
- Loai: class
- Vai tro: Mo ta cau truc bang du lieu (JPA entity) va quan he voi entity khac.

### Method
- (Khong co method dang ke trong file nay.)

## ArticlePublishedEvent

- File: src/main/java/com/example/news_daily/article/event/ArticlePublishedEvent.java
- Loai: class
- Vai tro: Dong goi du lieu su kien noi bo de truyen giua cac thanh phan.

### Method
- (Khong co method dang ke trong file nay.)

## ArticleRepository

- File: src/main/java/com/example/news_daily/article/repository/ArticleRepository.java
- Loai: interface
- Vai tro: Dinh nghia truy van du lieu qua Spring Data JPA cho entity lien quan.

### Method
- existsBySourceUrl(String sourceUrl): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- findBySourceUrl(String sourceUrl): Lay/tra cuu du lieu can thiet cho luong xu ly.
- findFirstBySourceUrlEndingWithOrderByCreatedAtDesc(String suffix): Lay/tra cuu du lieu can thiet cho luong xu ly.
- findBySourceUrlEndingWithOrderByCreatedAtDesc(String suffix): Lay/tra cuu du lieu can thiet cho luong xu ly.
- findByPublishedTrueAndSourceUrlContainingOrderByCreatedAtDesc(String sourceToken, Pageable pageable): Lay/tra cuu du lieu can thiet cho luong xu ly.
- findByPublishedTrue(): Lay/tra cuu du lieu can thiet cho luong xu ly.
- findByPublishedTrueOrderByCreatedAtDesc(): Lay/tra cuu du lieu can thiet cho luong xu ly.
- findByIdAndPublishedTrue(Long id): Lay/tra cuu du lieu can thiet cho luong xu ly.

## ArticleService

- File: src/main/java/com/example/news_daily/article/service/ArticleService.java
- Loai: interface
- Vai tro: Khai bao contract (hanh vi) cua service de cac tang khac goi thong nhat.

### Method
- createByAdmin(ArticleRequest request, String adminEmail): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.
- delete(Long id): Xoa du lieu hoac don trang thai khong con hieu luc.
- getAll(): Lay/tra cuu du lieu can thiet cho luong xu ly.
- getAllForAdmin(): Lay/tra cuu du lieu can thiet cho luong xu ly.
- getById(Long id): Lay/tra cuu du lieu can thiet cho luong xu ly.
- searchPublished(String keyword): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.

## ArticleServiceImpl

- File: src/main/java/com/example/news_daily/article/service/impl/ArticleServiceImpl.java
- Loai: class
- Vai tro: Chua nghiep vu chinh cua module, phoi hop repository/event/security de hoan thanh luong xu ly.

### Method
- createByAdmin(ArticleRequest request, String adminEmail): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.
- delete(Long id): Xoa du lieu hoac don trang thai khong con hieu luc.
- getAll(): Lay/tra cuu du lieu can thiet cho luong xu ly.
- getAllForAdmin(): Lay/tra cuu du lieu can thiet cho luong xu ly.
- getById(Long id): Lay/tra cuu du lieu can thiet cho luong xu ly.
- searchPublished(String keyword): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- resolveDescription(ArticleRequest request): Lay/tra cuu du lieu can thiet cho luong xu ly.
- deduplicateBySourceArticleId(List<Article> articles): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- articleIdentityKey(Article article): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- extractSourceIdSuffix(String sourceUrl): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.
- compareByContentQualityThenCreatedAt(Article left, Article right): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- contentQualityScore(Article article): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- isClearlyBetter(Article candidate, Article current): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.

## AuthController

- File: src/main/java/com/example/news_daily/auth/controller/AuthController.java
- Loai: class
- Vai tro: Nhan request HTTP, validate dau vao co ban va goi service de xu ly nghiep vu.

### Method
- login(@Valid @RequestBody LoginRequest request): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- register(@Valid @RequestBody RegisterRequest request): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.
- requestForgotPasswordCode(@Valid @RequestBody ForgotPasswordRequest request): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- verifyForgotPasswordCode(@Valid @RequestBody VerifyResetCodeRequest request): Kiem tra tinh hop le truoc khi thuc hien buoc tiep theo.
- resetForgotPassword(@Valid @RequestBody ResetPasswordRequest request): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- requestForgotPasswordCode(...): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- verifyForgotPasswordCode(...): Kiem tra tinh hop le truoc khi thuc hien buoc tiep theo.
- resetForgotPassword(...): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.

## AuthResponse

- File: src/main/java/com/example/news_daily/auth/dto/AuthResponse.java
- Loai: class
- Vai tro: Mo ta du lieu truyen qua API giua client va backend.

### Method
- (Khong co method dang ke trong file nay.)

## ForgotPasswordRequest

- File: src/main/java/com/example/news_daily/auth/dto/ForgotPasswordRequest.java
- Loai: class
- Vai tro: Mo ta du lieu truyen qua API giua client va backend.

### Method
- (Khong co method dang ke trong file nay.)

## LoginRequest

- File: src/main/java/com/example/news_daily/auth/dto/LoginRequest.java
- Loai: class
- Vai tro: Mo ta du lieu truyen qua API giua client va backend.

### Method
- (Khong co method dang ke trong file nay.)

## MessageResponse

- File: src/main/java/com/example/news_daily/auth/dto/MessageResponse.java
- Loai: class
- Vai tro: Mo ta du lieu truyen qua API giua client va backend.

### Method
- (Khong co method dang ke trong file nay.)

## RegisterRequest

- File: src/main/java/com/example/news_daily/auth/dto/RegisterRequest.java
- Loai: class
- Vai tro: Mo ta du lieu truyen qua API giua client va backend.

### Method
- (Khong co method dang ke trong file nay.)

## ResetPasswordRequest

- File: src/main/java/com/example/news_daily/auth/dto/ResetPasswordRequest.java
- Loai: class
- Vai tro: Mo ta du lieu truyen qua API giua client va backend.

### Method
- (Khong co method dang ke trong file nay.)

## VerifyResetCodeRequest

- File: src/main/java/com/example/news_daily/auth/dto/VerifyResetCodeRequest.java
- Loai: class
- Vai tro: Mo ta du lieu truyen qua API giua client va backend.

### Method
- (Khong co method dang ke trong file nay.)

## VerifyResetCodeResponse

- File: src/main/java/com/example/news_daily/auth/dto/VerifyResetCodeResponse.java
- Loai: class
- Vai tro: Mo ta du lieu truyen qua API giua client va backend.

### Method
- (Khong co method dang ke trong file nay.)

## AuthService

- File: src/main/java/com/example/news_daily/auth/service/AuthService.java
- Loai: interface
- Vai tro: Khai bao contract (hanh vi) cua service de cac tang khac goi thong nhat.

### Method
- login(LoginRequest request): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- register(RegisterRequest request): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.
- sendForgotPasswordCode(ForgotPasswordRequest request): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.
- verifyForgotPasswordCode(VerifyResetCodeRequest request): Kiem tra tinh hop le truoc khi thuc hien buoc tiep theo.
- resetPassword(ResetPasswordRequest request): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.

## AuthServiceImpl

- File: src/main/java/com/example/news_daily/auth/service/impl/AuthServiceImpl.java
- Loai: class
- Vai tro: Chua nghiep vu chinh cua module, phoi hop repository/event/security de hoan thanh luong xu ly.

### Method
- login(LoginRequest request): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- register(RegisterRequest request): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.
- sendForgotPasswordCode(ForgotPasswordRequest request): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.
- verifyForgotPasswordCode(VerifyResetCodeRequest request): Kiem tra tinh hop le truoc khi thuc hien buoc tiep theo.
- resetPassword(ResetPasswordRequest request): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- sendResetCodeEmail(String toEmail, String fullName, String verificationCode): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.
- cleanupExpiredSessions(): Xoa du lieu hoac don trang thai khong con hieu luc.
- normalizeEmail(String email): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.
- PasswordResetSession(String codeHash, long codeExpiresAt, String resetToken, long tokenExpiresAt, int failedCodeAttempts, long nextResendAllowedAt): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- PasswordResetSession(...): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.

## CommentController

- File: src/main/java/com/example/news_daily/comment/controller/CommentController.java
- Loai: class
- Vai tro: Nhan request HTTP, validate dau vao co ban va goi service de xu ly nghiep vu.

### Method
- create(@Valid @RequestBody CommentRequest request, Authentication authentication): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.
- getByArticle(@PathVariable Long articleId): Lay/tra cuu du lieu can thiet cho luong xu ly.
- update(@PathVariable Long commentId, @Valid @RequestBody CommentUpdateRequest request, Authentication authentication): Cap nhat trang thai hoac thong tin hien co.
- updateViaPatch(@PathVariable Long commentId, @Valid @RequestBody CommentUpdateRequest request, Authentication authentication): Cap nhat trang thai hoac thong tin hien co.
- delete(@PathVariable Long commentId, Authentication authentication): Xoa du lieu hoac don trang thai khong con hieu luc.
- deleteViaPost(@PathVariable Long commentId, Authentication authentication): Xoa du lieu hoac don trang thai khong con hieu luc.
- getMyComments(Authentication authentication): Lay/tra cuu du lieu can thiet cho luong xu ly.
- create(...): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.
- update(...): Cap nhat trang thai hoac thong tin hien co.
- updateViaPatch(...): Cap nhat trang thai hoac thong tin hien co.
- delete(...): Xoa du lieu hoac don trang thai khong con hieu luc.
- deleteViaPost(...): Xoa du lieu hoac don trang thai khong con hieu luc.

## CommentRequest

- File: src/main/java/com/example/news_daily/comment/dto/CommentRequest.java
- Loai: class
- Vai tro: Mo ta du lieu truyen qua API giua client va backend.

### Method
- (Khong co method dang ke trong file nay.)

## CommentResponse

- File: src/main/java/com/example/news_daily/comment/dto/CommentResponse.java
- Loai: class
- Vai tro: Mo ta du lieu truyen qua API giua client va backend.

### Method
- (Khong co method dang ke trong file nay.)

## CommentUpdateRequest

- File: src/main/java/com/example/news_daily/comment/dto/CommentUpdateRequest.java
- Loai: class
- Vai tro: Mo ta du lieu truyen qua API giua client va backend.

### Method
- (Khong co method dang ke trong file nay.)

## Comment

- File: src/main/java/com/example/news_daily/comment/entity/Comment.java
- Loai: class
- Vai tro: Mo ta cau truc bang du lieu (JPA entity) va quan he voi entity khac.

### Method
- (Khong co method dang ke trong file nay.)

## CommentCreatedEvent

- File: src/main/java/com/example/news_daily/comment/event/CommentCreatedEvent.java
- Loai: class
- Vai tro: Dong goi du lieu su kien noi bo de truyen giua cac thanh phan.

### Method
- (Khong co method dang ke trong file nay.)

## CommentRepository

- File: src/main/java/com/example/news_daily/comment/repository/CommentRepository.java
- Loai: interface
- Vai tro: Dinh nghia truy van du lieu qua Spring Data JPA cho entity lien quan.

### Method
- findByArticleIdOrderByCreatedAtDesc(Long articleId): Lay/tra cuu du lieu can thiet cho luong xu ly.
- findByUserEmailOrderByCreatedAtDesc(String email): Lay/tra cuu du lieu can thiet cho luong xu ly.
- findTop3ByUserEmailOrderByCreatedAtDesc(String email): Lay/tra cuu du lieu can thiet cho luong xu ly.
- deleteByArticleId(Long articleId): Xoa du lieu hoac don trang thai khong con hieu luc.

## CommentService

- File: src/main/java/com/example/news_daily/comment/service/CommentService.java
- Loai: interface
- Vai tro: Khai bao contract (hanh vi) cua service de cac tang khac goi thong nhat.

### Method
- create(CommentRequest request, String username): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.
- update(Long commentId, CommentUpdateRequest request, String username): Cap nhat trang thai hoac thong tin hien co.
- delete(Long commentId, String username): Xoa du lieu hoac don trang thai khong con hieu luc.
- getByArticle(Long articleId): Lay/tra cuu du lieu can thiet cho luong xu ly.
- getMyComments(String username): Lay/tra cuu du lieu can thiet cho luong xu ly.

## CommentServiceImpl

- File: src/main/java/com/example/news_daily/comment/service/impl/CommentServiceImpl.java
- Loai: class
- Vai tro: Chua nghiep vu chinh cua module, phoi hop repository/event/security de hoan thanh luong xu ly.

### Method
- create(CommentRequest request, String username): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.
- update(Long commentId, CommentUpdateRequest request, String username): Cap nhat trang thai hoac thong tin hien co.
- delete(Long commentId, String username): Xoa du lieu hoac don trang thai khong con hieu luc.
- getByArticle(Long articleId): Lay/tra cuu du lieu can thiet cho luong xu ly.
- getMyComments(String username): Lay/tra cuu du lieu can thiet cho luong xu ly.
- getUserByEmail(String email): Lay/tra cuu du lieu can thiet cho luong xu ly.
- validateCanManageComment(Comment comment, User actor): Kiem tra tinh hop le truoc khi thuc hien buoc tiep theo.
- mapToResponse(Comment comment): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.

## NotificationSocketConfig

- File: src/main/java/com/example/news_daily/common/config/NotificationSocketConfig.java
- Loai: class
- Vai tro: Cau hinh bean/ha tang (security, websocket, openapi, ...) cho ung dung.

### Method
- registerWebSocketHandlers(WebSocketHandlerRegistry registry): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.

## OpenApiConfig

- File: src/main/java/com/example/news_daily/common/config/OpenApiConfig.java
- Loai: class
- Vai tro: Cau hinh bean/ha tang (security, websocket, openapi, ...) cho ung dung.

### Method
- openAPI(): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.

## SecurityConfig

- File: src/main/java/com/example/news_daily/common/config/SecurityConfig.java
- Loai: class
- Vai tro: Cau hinh bean/ha tang (security, websocket, openapi, ...) cho ung dung.

### Method
- filterChain(HttpSecurity http, ObjectProvider<ClientRegistrationRepository> clientRegistrationRepositoryProvider): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- passwordEncoder(): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- authenticationManager(AuthenticationConfiguration configuration): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- corsConfigurationSource(): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- filterChain(...): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.

## WebSocketConfig

- File: src/main/java/com/example/news_daily/common/config/WebSocketConfig.java
- Loai: class
- Vai tro: Cau hinh bean/ha tang (security, websocket, openapi, ...) cho ung dung.

### Method
- registerStompEndpoints(StompEndpointRegistry registry): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.
- configureMessageBroker(MessageBrokerRegistry registry): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.

## EmailDeliveryException

- File: src/main/java/com/example/news_daily/common/exception/EmailDeliveryException.java
- Loai: class
- Vai tro: Chuan hoa loi va cach tra loi ra API.

### Method
- (Khong co method dang ke trong file nay.)

## ErrorResponse

- File: src/main/java/com/example/news_daily/common/exception/ErrorResponse.java
- Loai: class
- Vai tro: Chuan hoa loi va cach tra loi ra API.

### Method
- (Khong co method dang ke trong file nay.)

## GlobalExceptionHandler

- File: src/main/java/com/example/news_daily/common/exception/GlobalExceptionHandler.java
- Loai: class
- Vai tro: Chuan hoa loi va cach tra loi ra API.

### Method
- handleAuthenticationException(Exception ex): Xu ly su kien hoac request theo ngu canh cua thanh phan.
- handleValidationException(MethodArgumentNotValidException ex): Xu ly su kien hoac request theo ngu canh cua thanh phan.
- handleEmailDeliveryException(EmailDeliveryException ex): Xu ly su kien hoac request theo ngu canh cua thanh phan.
- handleNoResourceFoundException(NoResourceFoundException ex, HttpServletRequest request): Xu ly su kien hoac request theo ngu canh cua thanh phan.
- handleRuntimeException(RuntimeException ex): Xu ly su kien hoac request theo ngu canh cua thanh phan.
- handleException(Exception ex): Xu ly su kien hoac request theo ngu canh cua thanh phan.

## ApiResponse

- File: src/main/java/com/example/news_daily/common/response/ApiResponse.java
- Loai: class
- Vai tro: Chua logic thanh phan ApiResponse cua he thong.

### Method
- (Khong co method dang ke trong file nay.)

## CustomUserDetailService

- File: src/main/java/com/example/news_daily/common/security/jwt/CustomUserDetailService.java
- Loai: class
- Vai tro: Xu ly xac thuc, phan quyen, token hoac co che gioi han truy cap.

### Method
- loadUserByUsername(String username): Lay/tra cuu du lieu can thiet cho luong xu ly.

## JwtAuthenticationFilter

- File: src/main/java/com/example/news_daily/common/security/jwt/JwtAuthenticationFilter.java
- Loai: class
- Vai tro: Xu ly xac thuc, phan quyen, token hoac co che gioi han truy cap.

### Method
- doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain): Hook vong doi request/socket de chan hoac cho phep theo quy tac bao mat.
- resolveToken(HttpServletRequest request): Lay/tra cuu du lieu can thiet cho luong xu ly.

## JwtTokenProvider

- File: src/main/java/com/example/news_daily/common/security/jwt/JwtTokenProvider.java
- Loai: class
- Vai tro: Xu ly xac thuc, phan quyen, token hoac co che gioi han truy cap.

### Method
- validateConfig(): Kiem tra tinh hop le truoc khi thuc hien buoc tiep theo.
- getSigningKey(): Lay/tra cuu du lieu can thiet cho luong xu ly.
- generateToken(String username, String role): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- getAuthentication(String token): Lay/tra cuu du lieu can thiet cho luong xu ly.
- getUsernameFromJWT(String token): Lay/tra cuu du lieu can thiet cho luong xu ly.
- validateToken(String token): Kiem tra tinh hop le truoc khi thuc hien buoc tiep theo.
- parseClaims(String token): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- normalizeRole(String role): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.

## CustomOAuth2UserService

- File: src/main/java/com/example/news_daily/common/security/oauth2/CustomOAuth2UserService.java
- Loai: class
- Vai tro: Xu ly xac thuc, phan quyen, token hoac co che gioi han truy cap.

### Method
- loadUser(OAuth2UserRequest userRequest): Lay/tra cuu du lieu can thiet cho luong xu ly.

## OAuth2LoginSuccessHandler

- File: src/main/java/com/example/news_daily/common/security/oauth2/OAuth2LoginSuccessHandler.java
- Loai: class
- Vai tro: Xu ly xac thuc, phan quyen, token hoac co che gioi han truy cap.

### Method
- onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication): Xu ly su kien hoac request theo ngu canh cua thanh phan.

## LoginRateLimitFilter

- File: src/main/java/com/example/news_daily/common/security/ratelimit/LoginRateLimitFilter.java
- Loai: class
- Vai tro: Xu ly xac thuc, phan quyen, token hoac co che gioi han truy cap.

### Method
- shouldNotFilter(HttpServletRequest request): Hook vong doi request/socket de chan hoac cho phep theo quy tac bao mat.
- doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain): Hook vong doi request/socket de chan hoac cho phep theo quy tac bao mat.
- resolveClientKey(HttpServletRequest request): Lay/tra cuu du lieu can thiet cho luong xu ly.
- tryAcquire(long now, int maxAttempts, long windowMillis): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.

## TextEncodingUtils

- File: src/main/java/com/example/news_daily/common/util/TextEncodingUtils.java
- Loai: class
- Vai tro: Cung cap ham tien ich dung lai trong nhieu noi.

### Method
- repairUtf8Mojibake(String value): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.
- sanitizeTitle(String value): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.
- looksLikeMojibake(String value): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- mojibakeScore(String value): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- countOccurrences(String text, String token): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.

## DataInitializer

- File: src/main/java/com/example/news_daily/config/DataInitializer.java
- Loai: class
- Vai tro: Cau hinh bean/ha tang (security, websocket, openapi, ...) cho ung dung.

### Method
- run(String... args): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.

## NewsDailyApplication

- File: src/main/java/com/example/news_daily/NewsDailyApplication.java
- Loai: class
- Vai tro: Chua logic thanh phan NewsDailyApplication cua he thong.

### Method
- main(String[] args): Diem khoi dong ung dung Spring Boot.

## NotificationController

- File: src/main/java/com/example/news_daily/notification/controller/NotificationController.java
- Loai: class
- Vai tro: Nhan request HTTP, validate dau vao co ban va goi service de xu ly nghiep vu.

### Method
- markAsRead(@PathVariable Long id, Authentication authentication): Cap nhat trang thai hoac thong tin hien co.
- markAllAsRead(Authentication authentication): Cap nhat trang thai hoac thong tin hien co.
- getUnreadCount(Authentication authentication): Lay/tra cuu du lieu can thiet cho luong xu ly.
- myNotifications(...): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.

## NotificationResponse

- File: src/main/java/com/example/news_daily/notification/dto/NotificationResponse.java
- Loai: class
- Vai tro: Mo ta du lieu truyen qua API giua client va backend.

### Method
- (Khong co method dang ke trong file nay.)

## Notification

- File: src/main/java/com/example/news_daily/notification/entity/Notification.java
- Loai: class
- Vai tro: Mo ta cau truc bang du lieu (JPA entity) va quan he voi entity khac.

### Method
- (Khong co method dang ke trong file nay.)

## NotificationListener

- File: src/main/java/com/example/news_daily/notification/listener/NotificationListener.java
- Loai: class
- Vai tro: Lang nghe su kien noi bo va thuc hien hanh dong tiep theo.

### Method
- handleArticlePublished(ArticlePublishedEvent event): Xu ly su kien hoac request theo ngu canh cua thanh phan.

## NotificationRepository

- File: src/main/java/com/example/news_daily/notification/repository/NotificationRepository.java
- Loai: interface
- Vai tro: Dinh nghia truy van du lieu qua Spring Data JPA cho entity lien quan.

### Method
- findByUserOrderByCreatedAtDesc(User user): Lay/tra cuu du lieu can thiet cho luong xu ly.
- findByUserAndIsReadFalseOrderByCreatedAtDesc(User user): Lay/tra cuu du lieu can thiet cho luong xu ly.
- countByUserAndIsReadFalse(User user): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- findByIdAndUser(Long id, User user): Lay/tra cuu du lieu can thiet cho luong xu ly.

## NotificationServiceImpl

- File: src/main/java/com/example/news_daily/notification/service/impl/NotificationServiceImpl.java
- Loai: class
- Vai tro: Chua nghiep vu chinh cua module, phoi hop repository/event/security de hoan thanh luong xu ly.

### Method
- createNotification(String message): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.
- getMyNotifications(String email, boolean unreadOnly): Lay/tra cuu du lieu can thiet cho luong xu ly.
- markAsRead(Long id, String email): Cap nhat trang thai hoac thong tin hien co.
- markAllAsRead(String email): Cap nhat trang thai hoac thong tin hien co.
- getUnreadCount(String email): Lay/tra cuu du lieu can thiet cho luong xu ly.
- mapToResponse(Notification notification): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.

## NotificationService

- File: src/main/java/com/example/news_daily/notification/service/NotificationService.java
- Loai: interface
- Vai tro: Khai bao contract (hanh vi) cua service de cac tang khac goi thong nhat.

### Method
- createNotification(String message): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.
- getMyNotifications(String email, boolean unreadOnly): Lay/tra cuu du lieu can thiet cho luong xu ly.
- markAsRead(Long id, String email): Cap nhat trang thai hoac thong tin hien co.
- markAllAsRead(String email): Cap nhat trang thai hoac thong tin hien co.
- getUnreadCount(String email): Lay/tra cuu du lieu can thiet cho luong xu ly.

## NotificationWebSocketAuthInterceptor

- File: src/main/java/com/example/news_daily/notification/websocket/NotificationWebSocketAuthInterceptor.java
- Loai: class
- Vai tro: Xu ly giao tiep realtime qua WebSocket.

### Method
- beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes): Hook vong doi request/socket de chan hoac cho phep theo quy tac bao mat.
- afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception): Hook vong doi request/socket de chan hoac cho phep theo quy tac bao mat.
- resolveToken(ServerHttpRequest request): Lay/tra cuu du lieu can thiet cho luong xu ly.

## NotificationWebSocketHandler

- File: src/main/java/com/example/news_daily/notification/websocket/NotificationWebSocketHandler.java
- Loai: class
- Vai tro: Xu ly giao tiep realtime qua WebSocket.

### Method
- afterConnectionEstablished(WebSocketSession session): Hook vong doi request/socket de chan hoac cho phep theo quy tac bao mat.
- afterConnectionClosed(WebSocketSession session, CloseStatus status): Hook vong doi request/socket de chan hoac cho phep theo quy tac bao mat.
- sendToUser(String email, Notification notification): Tao du lieu moi hoac kich hoat mot tac vu nghiep vu.
- NotificationSocketPayload(Long id, String message, Long articleId, LocalDateTime createdAt, boolean isRead): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.

## UserController

- File: src/main/java/com/example/news_daily/user/controller/UserController.java
- Loai: class
- Vai tro: Nhan request HTTP, validate dau vao co ban va goi service de xu ly nghiep vu.

### Method
- getMyInfo(): Lay/tra cuu du lieu can thiet cho luong xu ly.
- updateMyInfo(@Valid @RequestBody UpdateProfileRequest request): Cap nhat trang thai hoac thong tin hien co.
- getAllUsers(): Lay/tra cuu du lieu can thiet cho luong xu ly.

## UpdateProfileRequest

- File: src/main/java/com/example/news_daily/user/dto/UpdateProfileRequest.java
- Loai: class
- Vai tro: Mo ta du lieu truyen qua API giua client va backend.

### Method
- (Khong co method dang ke trong file nay.)

## UpdateProfileResponse

- File: src/main/java/com/example/news_daily/user/dto/UpdateProfileResponse.java
- Loai: class
- Vai tro: Mo ta du lieu truyen qua API giua client va backend.

### Method
- (Khong co method dang ke trong file nay.)

## UserResponse

- File: src/main/java/com/example/news_daily/user/dto/UserResponse.java
- Loai: class
- Vai tro: Mo ta du lieu truyen qua API giua client va backend.

### Method
- (Khong co method dang ke trong file nay.)

## Role

- File: src/main/java/com/example/news_daily/user/entity/Role.java
- Loai: enum
- Vai tro: Mo ta cau truc bang du lieu (JPA entity) va quan he voi entity khac.

### Method
- (Khong co method dang ke trong file nay.)

## User

- File: src/main/java/com/example/news_daily/user/entity/User.java
- Loai: class
- Vai tro: Mo ta cau truc bang du lieu (JPA entity) va quan he voi entity khac.

### Method
- (Khong co method dang ke trong file nay.)

## UserRepository

- File: src/main/java/com/example/news_daily/user/repository/UserRepository.java
- Loai: interface
- Vai tro: Dinh nghia truy van du lieu qua Spring Data JPA cho entity lien quan.

### Method
- findByEmail(String email): Lay/tra cuu du lieu can thiet cho luong xu ly.
- findByEmailIgnoreCase(String email): Lay/tra cuu du lieu can thiet cho luong xu ly.
- existsByEmail(String email): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.
- existsByEmailIgnoreCase(String email): Thuc thi mot buoc xu ly nghiep vu trong class hien tai.

## UserServiceImpl

- File: src/main/java/com/example/news_daily/user/service/impl/UserServiceImpl.java
- Loai: class
- Vai tro: Chua nghiep vu chinh cua module, phoi hop repository/event/security de hoan thanh luong xu ly.

### Method
- getMyInfo(): Lay/tra cuu du lieu can thiet cho luong xu ly.
- updateMyInfo(UpdateProfileRequest request): Cap nhat trang thai hoac thong tin hien co.
- getAllUsers(): Lay/tra cuu du lieu can thiet cho luong xu ly.
- mapToResponse(User user): Bien doi/chuan hoa du lieu de dung an toan va nhat quan.
- getCurrentUser(): Lay/tra cuu du lieu can thiet cho luong xu ly.

## UserService

- File: src/main/java/com/example/news_daily/user/service/UserService.java
- Loai: interface
- Vai tro: Khai bao contract (hanh vi) cua service de cac tang khac goi thong nhat.

### Method
- getMyInfo(): Lay/tra cuu du lieu can thiet cho luong xu ly.
- updateMyInfo(UpdateProfileRequest request): Cap nhat trang thai hoac thong tin hien co.
- getAllUsers(): Lay/tra cuu du lieu can thiet cho luong xu ly.

