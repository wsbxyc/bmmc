package com.edu.b_f_m_share.constant;

/**
 * 文件上传模块常量
 * 包含文件大小限制、支持的文件类型、存储路径等专属常量
 */
public class FileUploadConstants {

    // ====================== 私有构造函数，防止实例化 ======================
    private FileUploadConstants() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    // ====================== 文件大小限制（字节） ======================
    /** 图片上传最大大小-5MB */
    public static final Long MAX_IMAGE_SIZE = 5 * 1024 * 1024L;
    /** 音乐文件上传最大大小-10MB */
    public static final Long MAX_MUSIC_SIZE = 10 * 1024 * 1024L;
    /** 普通文件上传最大大小-2MB */
    public static final Long MAX_COMMON_FILE_SIZE = 2 * 1024 * 1024L;

    // ====================== 支持的文件类型 ======================
    /** 图片类型-JPG */
    public static final String IMAGE_TYPE_JPG = "jpg";
    /** 图片类型-JPEG */
    public static final String IMAGE_TYPE_JPEG = "jpeg";
    /** 图片类型-PNG */
    public static final String IMAGE_TYPE_PNG = "png";
    /** 图片类型-WEBP */
    public static final String IMAGE_TYPE_WEBP = "webp";

    /** 音乐类型-MP3 */
    public static final String MUSIC_TYPE_MP3 = "mp3";
    /** 音乐类型-WAV */
    public static final String MUSIC_TYPE_WAV = "wav";
    /** 音乐类型-FLAC */
    public static final String MUSIC_TYPE_FLAC = "flac";

    // ====================== 文件类型标识 ======================
    /** 文件类型-图书 */
    public static final String TYPE_BOOKS = "books";
    /** 文件类型-电影 */
    public static final String TYPE_FILMS = "films";
    /** 文件类型-音乐 */
    public static final String TYPE_MUSICS = "musics";
    /** 文件类型-动态 */
    public static final String TYPE_MOMENTS = "moments";
    /** 文件类型-评论 */
    public static final String TYPE_COMMENTS = "comments";
    /** 文件类型-聊天 */
    public static final String TYPE_CHAT = "chat";
    /** 文件类型-上传 */
    public static final String TYPE_UPLOADS = "uploads";

    // ====================== URL路径前缀 ======================
    /** 头像URL路径前缀 */
    public static final String UPLOAD_PATH_AVATAR = "/images/uploads/";
    /** 图书封面URL路径前缀 */
    public static final String UPLOAD_PATH_BOOKS = "/images/books/";
    /** 电影封面URL路径前缀 */
    public static final String UPLOAD_PATH_FILMS = "/images/films/";
    /** 音乐封面URL路径前缀 */
    public static final String UPLOAD_PATH_MUSICS = "/images/musics/";
    /** 动态图片URL路径前缀 */
    public static final String UPLOAD_PATH_MOMENTS = "/images/moments/";
    /** 评论图片URL路径前缀 */
    public static final String UPLOAD_PATH_COMMENTS = "/images/comments/";
    /** 聊天图片URL路径前缀 */
    public static final String UPLOAD_PATH_CHAT = "/images/chat/";
    /** 上传文件URL路径前缀 */
    public static final String UPLOAD_PATH_UPLOADS = "/images/uploads/";

    // ====================== 存储基础路径 ======================
    /** 存储基础路径 - 使用项目资源目录 */
    private static final String STORAGE_BASE_PATH = "D:/毕业论文/项目代码/B_F_M_Share/src/main/resources/static/images/";

    /**
     * 根据URL路径前缀获取完整的存储路径
     * @param urlPath URL路径前缀
     * @return 完整的本地存储路径
     */
    public static String getStoragePath(String urlPath) {
        // 只取最后一级目录名，避免路径重复
        // 例如: "/images/moments/" -> "moments"
        String[] parts = urlPath.split("/");
        String lastPart = parts[parts.length - 1];
        if (lastPart.isEmpty() && parts.length >= 2) {
            lastPart = parts[parts.length - 2];
        }
        return STORAGE_BASE_PATH + lastPart + "/";
    }
}
