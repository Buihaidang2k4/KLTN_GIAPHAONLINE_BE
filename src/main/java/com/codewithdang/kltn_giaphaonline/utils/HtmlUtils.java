package com.codewithdang.kltn_giaphaonline.utils;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.safety.Safelist;

public class HtmlUtils {

    /** Địa chỉ giả chỉ để jsoup kiểm tra được giao thức của liên kết tương đối (vẫn giữ nguyên tương đối). */
    private static final String RELATIVE_BASE = "http://localhost/";

    /** Giữ định dạng của trình soạn thảo (style, class, video) nhưng bỏ script và thuộc tính sự kiện. */
    private static final Safelist ARTICLE_SAFELIST = Safelist.relaxed()
            .addTags("figure", "figcaption", "hr", "s", "video", "source")
            .addAttributes(":all", "style", "class")
            .addAttributes("a", "target", "rel")
            .addAttributes("video", "src", "poster", "controls", "width", "height")
            .addAttributes("source", "src", "type")
            .addProtocols("video", "src", "http", "https")
            .addProtocols("source", "src", "http", "https")
            .preserveRelativeLinks(true);

    /**
     * Làm sạch HTML do người dùng nhập trước khi lưu để chống XSS.
     */
    public static String sanitize(String html) {
        if (html == null) return null;
        return Jsoup.clean(html, RELATIVE_BASE, ARTICLE_SAFELIST);
    }

    /**
     * Chuyển HTML thành text thuần để làm tóm tắt
     */
    public static String toPlainText(String html) {
        if (html == null) return "";
        return Jsoup.parse(html).text();
    }

    /**
     * Lấy URL của hình ảnh đầu tiên trong bài viết
     */
    public static String getFirstImageUrl(String html) {
        Document doc = Jsoup.parse(html);
        return doc.select("img").attr("src");
    }
}