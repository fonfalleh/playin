package io.github.fonfalleh.songuploader;

import com.github.tomakehurst.wiremock.http.Request;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import com.github.tomakehurst.wiremock.stubbing.ServeEvent;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Set;
import java.util.stream.Collectors;

import static com.github.tomakehurst.wiremock.client.WireMock.getAllServeEvents;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;

@WireMockTest(httpPort = 7070)
class SongUploaderTest {

    private static final String URL = "/formupload";

    @Test
    void testDir() {
        stubFor(post(URL));
        Main.main(new String[]{"target/songs/blinka_lilla"});
        verify(postRequestedFor(urlEqualTo(URL)));

        ArrayList<Request.Part> parts = new ArrayList<>(getAllServeEvents().getFirst().getRequest().getParts());
        Assertions.assertEquals("blinka_lilla.musicxml", parts.getFirst().getFileName());
        Assertions.assertEquals("metadata", parts.getLast().getFileName());
    }

    // Kinda barebones and fragile, but just to make a point
    @Test
    void testSubdirs() {
        stubFor(post(URL));
        Main.main(new String[]{"target/songs", "-r"});
        verify(8, postRequestedFor(urlEqualTo(URL)));
        Set<String> uploadedFilenames = getAllServeEvents().stream()
                .map(ServeEvent::getRequest)
                .flatMap(r -> r.getParts().stream())
                .map(Request.Part::getFileName)
                .collect(Collectors.toSet());

        Set<String> someExpected = Set.of(
                "blinka_lilla.musicxml",
                "juljul_nordqvist.musicxml",
                "Mer_hahn_en_neue_Oberkeet.mid",
                "metadata",
                "studentsång.mid",
                "Sång_foer_Nordiska_ynglingar.mscx"
        );

        Assertions.assertTrue(uploadedFilenames.containsAll(someExpected));
    }

}
