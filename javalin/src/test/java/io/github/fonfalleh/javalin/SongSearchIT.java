package io.github.fonfalleh.javalin;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.fonfalleh.javalin.search.SongSearchHandler;
import io.github.fonfalleh.songuploader.FormUploadHelper;
import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import io.javalin.testtools.Response;
import io.javalin.testtools.ResponseBody;
import org.apache.solr.client.solrj.request.json.JsonQueryRequest;
import org.apache.solr.common.SolrDocumentList;
import org.apache.solr.common.util.NamedList;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SongSearchIT extends ITBase {

    ObjectMapper mapper = new ObjectMapper();

    void indexSongs() {
        Javalin indexApp = newAppInstance();

        JavalinTest.test(indexApp, (server, client) -> {
            FormUploadHelper.uploadChildDirectories( // TODO doesn't listen to errors in solr, just fire and forget
                    new File("target/songs").getPath(),
                    FormUploadHelper.getUriForPort(server.port()));
        });
    }

    @BeforeEach
    void ensureIndexed() {
        if (verifyIndexedDocs()) {
            return;
        }
        indexSongs();
        for (int i = 0; !verifyIndexedDocs() && i < 100; i++) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private boolean verifyIndexedDocs() {
        Set<String> wantedIds = Set.of(
                "bach_oberkeet",
                "blinka_lilla",
                "juljul_nordqvist",
                "pacius_fredman13",
                "pacius_sång_för_nordiska_ynglingar_muse",
                "pacius_studentsång",
                "pacius_vårsång",
                "prinsgustaf_vårsång"
        );
        try {
            JsonQueryRequest jsonQueryRequest = new JsonQueryRequest()
                    .setQuery("*:*")
                    .withFilter("id:(" + String.join(" OR ", wantedIds) + ")");
            NamedList<Object> response = solrClient.request(jsonQueryRequest);

            return ((SolrDocumentList) response.get("response")).getNumFound() == wantedIds.size();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @DisplayName("First hit query tests")
    @ParameterizedTest(name = "Expect query \"{0}\" to have document \"{1}\" as first hit.")
    @CsvSource({
            "Blinka lilla stjärna,   blinka_lilla",
            "c' c' g' g' a' a' g',   blinka_lilla",
            "c c g g a a g,          blinka_lilla",
            "d d a a b b a,          blinka_lilla",
            "glans över vita skogar, juljul_nordqvist",
            "Bellman,                pacius_fredman13"
    })
    void testExpectedFirstHit(String query, String expectedId) {
        JavalinTest.test(app, (server, client) -> {
            Response response = client.get("/solrj?%s=%s".formatted(SongSearchHandler.QUERY_PARAM, URLEncoder.encode(query, StandardCharsets.UTF_8)));
            ResponseBody body = response.body();
            Assertions.assertEquals(200, response.code());
            SolrResponse solrResponse = mapper.readValue(body.string(), SolrResponse.class);
            Map<String, Object> first = solrResponse.response().docs().getFirst();
            Assertions.assertEquals(expectedId, first.get("id"));
        });
    }

    @DisplayName("Composer facet test")
    @ParameterizedTest(name = "Expecting all hits to have composer \"{0}\" when applying filter.")
    @CsvSource({
            "Fredrik Pacius",
            "Carl Michael Bellman",
            "Gustaf Nordqvist",
            "Johann Sebastian Bach",
            "Prins Gustaf",
            "Trad.",
    })
    @SuppressWarnings("unchecked")
    void testFacets(String composer) {
        JavalinTest.test(app, (server, client) -> {
            Response response = client.get("/solrj?%s=%s".formatted(SongSearchHandler.COMPOSER_PARAM, URLEncoder.encode(composer, StandardCharsets.UTF_8)));
            Assertions.assertEquals(200, response.code());
            SolrResponse solrResponse = mapper.readValue(response.body().string(), SolrResponse.class);
            solrResponse.response().docs().forEach(d -> Assertions.assertTrue(
                    ((List<String>) d.get("composer")).contains(composer))
            );
        });
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record SolrResponse(Body response) {
        @JsonIgnoreProperties(ignoreUnknown = true)
        record Body(Long numFound, List<Map<String, Object>> docs) {
        }
    }
}
