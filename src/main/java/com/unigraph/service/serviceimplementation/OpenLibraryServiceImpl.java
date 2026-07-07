package com.unigraph.service.serviceimplementation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.unigraph.service.service.OpenLibraryService;
import com.unigraph.service.service.RestApiService;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import com.unigraph.service.service.CourseEnrichmentResult;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class OpenLibraryServiceImpl implements OpenLibraryService {

    private final RestApiService restApiService;
    private final ObjectMapper objectMapper;
    private static final String OPEN_LIBRARY_URL = "https://openlibrary.org/search.json?title=";

    public OpenLibraryServiceImpl( RestApiService restApiService, ObjectMapper objectMapper) {
        this.restApiService = restApiService;
        this.objectMapper = objectMapper;
    }

    @Override
    public CourseEnrichmentResult enrichCourse(String courseTitle) {
        try {
            String url = OPEN_LIBRARY_URL +  URLEncoder.encode(courseTitle, StandardCharsets.UTF_8);//courseTitle.replace(" ", "+");//formating url: Don't use concatination
            // uri for url encoding
            String rawJson = restApiService.get(url);//webclient (rest templtet)
            //object rather then string
            JsonNode root = objectMapper.readTree(rawJson);
            JsonNode docs = root.path("docs");
            if (docs.isMissingNode() || !docs.isArray() || docs.size() == 0) {
                return new CourseEnrichmentResult(null, null);
            }
            String isbn     = null;
            String coverUrl = null;
            // ── Search first 5 results for a doc that has both isbn and cover_i ──
//            int limit = Math.min(10, docs.size());
//            for (int i = 0; i < limit; i++) {
//                JsonNode doc = docs.get(i);
//                JsonNode isbnNode = doc.path("cover_edition_key");//isbn number
//                if (isbn == null && isbnNode.isArray() && isbnNode.size() > 0) {
//                    isbn = isbnNode.get(0).asText();
//                }
//                JsonNode coverNode = doc.path("cover_i");
//                if (coverUrl == null && !coverNode.isMissingNode()) {
//                    long coverId = coverNode.asLong();
//                    coverUrl = "https://covers.openlibrary.org/b/id/" + coverId + "-M.jpg";
//                }
//                if (isbn != null && coverUrl != null) break;
//            }
            for (JsonNode doc : docs) {
                JsonNode isbnNode = doc.path("isbn");
                if (isbn == null && isbnNode.isArray() && isbnNode.size() > 0) {
                    isbn = isbnNode.get(0).asText();
                }
                JsonNode coverNode = doc.path("cover_i");
                if (coverUrl == null && !coverNode.isMissingNode()) {
                    coverUrl = "https://covers.openlibrary.org/b/id/"
                            + coverNode.asLong() + "-M.jpg";
                }
                if (isbn != null && coverUrl != null)
                    break;
            }
            return new CourseEnrichmentResult(isbn, coverUrl);
        } catch (RestClientException e) {
            System.err.println("OpenLibrary API call failed: " + e.getMessage());
            return new CourseEnrichmentResult(null, null);
        } catch (Exception e) {
            System.err.println("Failed to parse OpenLibrary response: " + e.getMessage());
            return new CourseEnrichmentResult(null, null);
        }
    }
}