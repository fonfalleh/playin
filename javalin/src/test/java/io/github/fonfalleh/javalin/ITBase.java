package io.github.fonfalleh.javalin;

import io.github.fonfalleh.config.Enrichers;
import io.github.fonfalleh.config.SolrClientFactory;
import io.github.fonfalleh.javalin.search.SongSearchHandler;
import io.github.fonfalleh.playin.indexer.Indexer;
import io.javalin.Javalin;
import org.apache.solr.client.solrj.SolrClient;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mockito;

public abstract class ITBase {

    SolrClient solrClient;
    Indexer indexer;
    Javalin app;

    @BeforeEach
    void setup() {
        // TODO minimal setup? Or full E2E?
        solrClient = Mockito.spy(SolrClientFactory.getClient());
        indexer = new Indexer(Enrichers.getEnricherMap(), solrClient);
        app = newAppInstance();
    }

    Javalin newAppInstance() {
        return Main.javalinApp(
                new SongSearchHandler(solrClient),
                indexer,
                Main.createTemplateEngine(),
                solrClient);
    }
}
