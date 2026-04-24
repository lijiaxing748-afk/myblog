package com.myBlog.Crawler.platform;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.myBlog.Crawler.AbstractNewsCrawler;
import com.myBlog.Dto.NewsArticleDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 抖音热点爬虫
 * API: https://www.douyin.com/aweme/v1/web/hot/search/list/
 */
@Component
public class DouyinCrawler extends AbstractNewsCrawler {

    @Override
    public String getPlatformName() {
        return "抖音";
    }

    @Override
    protected String getApiUrl() {
        return "https://www.douyin.com/aweme/v1/web/hot/search/list/";
    }

    @Override
    protected String doRequest() {
        return HttpRequest.get(getApiUrl())
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .header("Accept", "application/json, text/plain, */*")
                .header("Referer", "https://www.douyin.com/")
                .header("Cookie", "")
                .timeout(10000)
                .execute()
                .body();
    }

    @Override
    protected List<NewsArticleDTO> parseResponse(JSONObject responseJson) {
        List<NewsArticleDTO> articles = new ArrayList<>();

        JSONObject data = responseJson.getJSONObject("data");
        if (data == null) return articles;

        JSONArray wordList = data.getJSONArray("word_list");
        if (wordList == null) return articles;

        for (int i = 0; i < Math.min(wordList.size(), 30); i++) {
            JSONObject item = wordList.getJSONObject(i);
            if (item == null) continue;

            String word = item.getStr("word", "");
            if (word.isEmpty()) continue;

            String sentenceId = item.getStr("sentence_id", String.valueOf(i));

            NewsArticleDTO dto = new NewsArticleDTO();
            dto.setUniqueKey(generateUniqueKey("douyin", sentenceId));
            dto.setTitle(word);

            // 摘要
            String eventTime = item.getStr("event_time", "");
            dto.setSummary(eventTime.isEmpty() ? word : eventTime);

            // 链接
            dto.setContentUrl("https://www.douyin.com/search/" + word);

            // 封面图 - 抖音热点的word_cover
            JSONObject wordCover = item.getJSONObject("word_cover");
            if (wordCover != null) {
                JSONArray urlList = wordCover.getJSONArray("url_list");
                if (urlList != null && !urlList.isEmpty()) {
                    dto.setCoverImage(urlList.getStr(0));
                }
            }

            dto.setCategoryId(4); // 娱乐分类
            dto.setSourcePlatform("抖音");
            dto.setAuthor("抖音热点");
            dto.setPublishTime(LocalDateTime.now());

            // 热度值
            Integer hotValue = item.getInt("hot_value", 0);
            dto.setHotValue(hotValue);

            articles.add(dto);
        }

        return articles;
    }
}