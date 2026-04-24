package com.myBlog.Util;

import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

/**
 * Markdown 工具类
 */
public class MarkdownUtil {

    private static final Parser parser = Parser.builder().build();
    private static final HtmlRenderer renderer = HtmlRenderer.builder().build();

    /**
     * 将 Markdown 转换为 HTML
     */
    public static String markdownToHtml(String markdown) {
        if (markdown == null || markdown.isEmpty()) {
            return "";
        }
        Node document = parser.parse(markdown);
        return renderer.render(document);
    }

    /**
     * 计算阅读时长（分钟）
     * @param content 文章内容
     * @param wordsPerMinute 每分钟阅读字数，中文建议60，英文建议200
     */
    public static int calculateReadingTime(String content, int wordsPerMinute) {
        if (content == null || content.isEmpty()) {
            return 0;
        }
        int wordCount = countWords(content);
        int minutes = (int) Math.ceil((double) wordCount / wordsPerMinute);
        return Math.max(1, minutes); // 至少1分钟
    }

    /**
     * 统计字数
     */
    public static int countWords(String content) {
        if (content == null || content.isEmpty()) {
            return 0;
        }
        // 移除 Markdown 标记
        String text = content.replaceAll("```[\\s\\S]*?```", "") // 代码块
                .replaceAll("`[^`]*`", "") // 行内代码
                .replaceAll("!\\[.*?\\]\\(.*?\\)", "") // 图片
                .replaceAll("\\[.*?\\]\\(.*?\\)", "") // 链接
                .replaceAll("[#*_~`>-]", "") // Markdown 符号
                .trim();

        // 统计中文字符和英文单词
        int chineseCount = 0;
        int englishCount = 0;

        for (char c : text.toCharArray()) {
            if (c >= 0x4E00 && c <= 0x9FA5) {
                chineseCount++;
            }
        }

        String[] words = text.split("\\s+");
        for (String word : words) {
            if (word.matches("[a-zA-Z]+")) {
                englishCount++;
            }
        }

        return chineseCount + englishCount;
    }

    /**
     * 生成文章摘要
     * @param content Markdown 内容
     * @param maxLength 最大长度
     */
    public static String generateSummary(String content, int maxLength) {
        if (content == null || content.isEmpty()) {
            return "";
        }

        // 移除 Markdown 标记，只保留纯文本
        String text = content.replaceAll("```[\\s\\S]*?```", "")
                .replaceAll("`[^`]*`", "")
                .replaceAll("!\\[.*?\\]\\(.*?\\)", "")
                .replaceAll("\\[.*?\\]\\(.*?\\)", "$1")
                .replaceAll("[#*_~`>-]", "")
                .replaceAll("\\s+", " ")
                .trim();

        if (text.length() <= maxLength) {
            return text;
        }

        return text.substring(0, maxLength) + "...";
    }
}
