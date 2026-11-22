package io.github.fonfalleh.javalin;

import io.github.fonfalleh.config.Enrichers;
import io.github.fonfalleh.config.SolrClientFactory;
import io.github.fonfalleh.javalin.formupload.FormUploadHandler;
import io.github.fonfalleh.javalin.lily.LilyHandler;
import io.github.fonfalleh.javalin.search.SolrJSearchHandler;
import io.github.fonfalleh.javalin.search.SongSearchHandler;
import io.github.fonfalleh.playin.indexer.Indexer;
import io.javalin.Javalin;
import io.javalin.apibuilder.ApiBuilder;
import org.apache.solr.client.solrj.SolrClient;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mockito;

public abstract class ITBase {

    SolrClient solrClient;
    Indexer indexer;
    Javalin app;

    @BeforeEach
    void setup() {
        solrClient = Mockito.spy(SolrClientFactory.getClient());
        indexer = new Indexer(Enrichers.getEnricherMap(), solrClient);
        app = newAppInstance();
    }

    Javalin newAppInstance() {
        return Javalin.create(config -> {
            Main.addRoutes(config, solrClient);
        });
    }
}
